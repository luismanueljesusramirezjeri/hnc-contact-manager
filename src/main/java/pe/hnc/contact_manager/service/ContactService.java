package pe.hnc.contact_manager.service;

import jakarta.validation.Valid;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import pe.hnc.contact_manager.dto.ContactCreateDTO;
import pe.hnc.contact_manager.dto.ContactUpdateDTO;
import pe.hnc.contact_manager.models.Contact;
import pe.hnc.contact_manager.models.ContactEmail;
import pe.hnc.contact_manager.models.ContactPhone;
import pe.hnc.contact_manager.models.Role;
import pe.hnc.contact_manager.models.User;
import pe.hnc.contact_manager.repository.ContactRepository;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@Validated
public class ContactService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ContactService.class);
    private static final long MAX_PHOTO_SIZE = 2L * 1024 * 1024;
    private static final int MAX_PHOTO_WIDTH = 4096;
    private static final int MAX_PHOTO_HEIGHT = 4096;
    private static final byte[] PNG_SIGNATURE = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    private final ContactRepository contactRepository;
    private final Path photoStorageDirectory;

    public ContactService(
            ContactRepository contactRepository,
            @Value("${app.upload.contact-photos-dir}") String photoStorageDirectory
    ) {
        this.contactRepository = contactRepository;
        if (photoStorageDirectory.isBlank()) {
            throw new IllegalArgumentException("Debe configurarse el directorio de fotografías");
        }
        this.photoStorageDirectory = Paths.get(photoStorageDirectory).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public List<Contact> listContacts(User actor) {
        requireActiveUser(actor);
        List<Contact> contacts = contactRepository.findAll();
        contacts.forEach(this::initializeAssociations);
        return contacts;
    }

    @Transactional(readOnly = true)
    public List<Contact> searchContacts(String query, User actor) {
        requireActiveUser(actor);
        if (query == null || query.isBlank()) {
            return listContacts(actor);
        }
        String term = query.trim();
        List<Contact> contacts = contactRepository
                .findByDniContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        term, term, term
                );
        contacts.forEach(this::initializeAssociations);
        return contacts;
    }

    @Transactional(readOnly = true)
    public Contact findById(Long id, User actor) {
        requireActiveUser(actor);
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Contact not found: " + id));
        initializeAssociations(contact);
        return contact;
    }

    @Transactional(readOnly = true)
    public Optional<Contact> findByDni(String dni, User actor) {
        requireActiveUser(actor);
        return contactRepository.findByDni(dni).map(contact -> {
            initializeAssociations(contact);
            return contact;
        });
    }

    @Transactional(readOnly = true)
    public boolean existsByDni(String dni, User actor) {
        requireActiveUser(actor);
        return contactRepository.existsByDni(dni);
    }

    @Transactional
    public Contact createContact(@Valid ContactCreateDTO contactCreateDTO, MultipartFile photo, User actor) {
        requireActiveUser(actor);
        Objects.requireNonNull(contactCreateDTO, "Contact data is required");
        validateUniqueEmails(contactCreateDTO.emails());

        if (contactRepository.existsByDni(contactCreateDTO.dni())) {
            throw new IllegalArgumentException("Ya existe un contacto con ese DNI");
        }

        String photoPath = storePhoto(photo);
        registerDeleteOnRollback(photoPath);

        Contact contact = new Contact();
        contact.setFirstName(contactCreateDTO.firstName());
        contact.setLastName(contactCreateDTO.lastName());
        contact.setDni(contactCreateDTO.dni());
        contact.setPhotoPath(photoPath);
        contact.setCreatedBy(actor);
        replacePhones(contact, contactCreateDTO.phones());
        replaceEmails(contact, contactCreateDTO.emails());

        return contactRepository.save(contact);
    }

    @Transactional
    public Contact updateContact(Long id, @Valid ContactUpdateDTO contactUpdateDTO, MultipartFile newPhoto, User actor) {
        requireActiveUser(actor);
        Objects.requireNonNull(contactUpdateDTO, "Contact data is required");
        validateUniqueEmails(contactUpdateDTO.emails());

        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Contact not found: " + id));
        String previousPhotoPath = contact.getPhotoPath();

        contact.setFirstName(contactUpdateDTO.firstName());
        contact.setLastName(contactUpdateDTO.lastName());
        contact.setUpdatedBy(actor);
        replacePhones(contact, contactUpdateDTO.phones());
        replaceEmails(contact, contactUpdateDTO.emails());

        if (newPhoto != null && !newPhoto.isEmpty()) {
            String newPhotoPath = storePhoto(newPhoto);
            registerDeleteOnRollback(newPhotoPath);
            contact.setPhotoPath(newPhotoPath);
            contactRepository.save(contact);
            registerDeleteAfterCommit(previousPhotoPath);
            return contact;
        }

        return contactRepository.save(contact);
    }

    @Transactional
    public void deleteContact(Long id, User actor) {
        requireAdministrator(actor);
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Contact not found: " + id));
        String photoPath = contact.getPhotoPath();

        contactRepository.delete(contact);
        registerDeleteAfterCommit(photoPath);
    }

    private void replacePhones(Contact contact, List<String> phones) {
        if (phones == null || phones.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un teléfono");
        }

        contact.getPhones().clear();
        for (String phone : phones) {
            ContactPhone contactPhone = new ContactPhone();
            contactPhone.setPhone(Objects.requireNonNull(phone, "Phone number cannot be null"));
            contactPhone.setContact(contact);
            contact.getPhones().add(contactPhone);
        }
    }

    private void replaceEmails(Contact contact, List<String> emails) {
        if (emails == null || emails.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un correo electrónico");
        }

        contact.getEmails().clear();
        for (String email : emails) {
            ContactEmail contactEmail = new ContactEmail();
            contactEmail.setEmail(Objects.requireNonNull(email, "Email address cannot be null"));
            contactEmail.setContact(contact);
            contact.getEmails().add(contactEmail);
        }
    }

    private String storePhoto(MultipartFile photo) {
        if (photo == null || photo.isEmpty()) {
            throw new IllegalArgumentException("Selecciona una fotografía para el contacto");
        }
        if (photo.getSize() > MAX_PHOTO_SIZE) {
            throw new IllegalArgumentException("La fotografía no puede superar los 2 MB");
        }

        try (InputStream input = photo.getInputStream()) {
            byte[] contents = input.readNBytes((int) MAX_PHOTO_SIZE + 1);
            if (contents.length > MAX_PHOTO_SIZE) {
                throw new IllegalArgumentException("La fotografía no puede superar los 2 MB");
            }

            String extension = detectImageExtension(contents);
            validateDecodableImage(contents, extension);
            Files.createDirectories(photoStorageDirectory);
            String filename = UUID.randomUUID() + extension;
            Path destination = photoStorageDirectory.resolve(filename);
            Files.write(destination, contents, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            return filename;
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not store contact photo", exception);
        }
    }

    private String detectImageExtension(byte[] contents) {
        if (startsWith(contents, PNG_SIGNATURE)) {
            return ".png";
        }
        if (contents.length >= 3
                && (contents[0] & 0xFF) == 0xFF
                && (contents[1] & 0xFF) == 0xD8
                && (contents[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        if (contents.length >= 12
                && contents[0] == 'R'
                && contents[1] == 'I'
                && contents[2] == 'F'
                && contents[3] == 'F'
                && contents[8] == 'W'
                && contents[9] == 'E'
                && contents[10] == 'B'
                && contents[11] == 'P') {
            return ".webp";
        }
        throw new IllegalArgumentException("La fotografía debe estar en formato JPG, PNG o WebP");
    }

    private void validateDecodableImage(byte[] contents, String extension) {
        try (ImageInputStream imageInput = ImageIO.createImageInputStream(new ByteArrayInputStream(contents))) {
            if (imageInput == null) {
                throw new IllegalArgumentException("La fotografía no es una imagen válida");
            }

            var readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("La fotografía no es una imagen válida");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                String format = reader.getFormatName();
                boolean supportedFormat = switch (extension) {
                    case ".jpg" -> format.equalsIgnoreCase("JPEG") || format.equalsIgnoreCase("JPG");
                    case ".png" -> format.equalsIgnoreCase("PNG");
                    case ".webp" -> format.equalsIgnoreCase("WebP");
                    default -> false;
                };
                if (!supportedFormat) {
                    throw new IllegalArgumentException("La fotografía no es una imagen válida");
                }

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width > MAX_PHOTO_WIDTH || height > MAX_PHOTO_HEIGHT) {
                    throw new IllegalArgumentException("La fotografía no puede superar 4096 x 4096 píxeles");
                }

                BufferedImage decodedImage = reader.read(0);
                if (decodedImage == null) {
                    throw new IllegalArgumentException("La fotografía no es una imagen válida");
                }
                decodedImage.flush();
            } finally {
                reader.dispose();
            }
        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (IOException | RuntimeException exception) {
            throw new IllegalArgumentException("La fotografía está dañada o no se puede leer", exception);
        }
    }

    private void validateUniqueEmails(List<String> emails) {
        if (emails == null) {
            return;
        }
        Set<String> normalizedEmails = new HashSet<>();
        for (String email : emails) {
            if (email != null && !normalizedEmails.add(email.trim().toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("No repitas direcciones de correo en el mismo contacto");
            }
        }
    }

    private boolean startsWith(byte[] value, byte[] prefix) {
        if (value.length < prefix.length) {
            return false;
        }
        for (int index = 0; index < prefix.length; index++) {
            if (value[index] != prefix[index]) {
                return false;
            }
        }
        return true;
    }

    private void initializeAssociations(Contact contact) {
        contact.getPhones().size();
        contact.getEmails().size();
    }

    private void requireActiveUser(User actor) {
        if (actor == null || !actor.isEnabled() || actor.getRole() == null) {
            throw new SecurityException("An enabled authenticated user is required");
        }
    }

    private void requireAdministrator(User actor) {
        requireActiveUser(actor);
        if (actor.getRole() != Role.ADMIN) {
            throw new SecurityException("Solo administradores pueden modificar contactos");
        }
    }

    private void registerDeleteOnRollback(String relativePhotoPath) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            try {
                deleteStoredPhoto(relativePhotoPath);
            } catch (IOException exception) {
                throw new UncheckedIOException("Could not clean up contact photo without a transaction", exception);
            }
            throw new IllegalStateException("Photo storage requires an active transaction");
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    try {
                        deleteStoredPhoto(relativePhotoPath);
                    } catch (IOException | RuntimeException exception) {
                        LOGGER.error("Could not remove uncommitted contact photo {}", relativePhotoPath, exception);
                    }
                }
            }
        });
    }

    private void registerDeleteAfterCommit(String relativePhotoPath) {
        if (relativePhotoPath == null || relativePhotoPath.isBlank()) {
            return;
        }
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("Photo cleanup requires an active transaction");
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    deleteStoredPhoto(relativePhotoPath);
                } catch (IOException | RuntimeException exception) {
                    LOGGER.error("Could not remove obsolete contact photo {}", relativePhotoPath, exception);
                }
            }
        });
    }

    private void deleteStoredPhoto(String relativePhotoPath) throws IOException {
        Path relativePath = Paths.get(relativePhotoPath);
        if (relativePath.isAbsolute() || relativePath.getNameCount() != 1) {
            throw new IllegalStateException("Stored contact photo path must be a relative filename");
        }

        Path photoPath = photoStorageDirectory.resolve(relativePath).normalize();
        if (!photoPath.startsWith(photoStorageDirectory)) {
            throw new IllegalStateException("Stored contact photo path is outside the configured directory");
        }
        Files.deleteIfExists(photoPath);
    }
}
