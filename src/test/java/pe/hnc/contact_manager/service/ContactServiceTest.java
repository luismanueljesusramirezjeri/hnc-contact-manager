
package pe.hnc.contact_manager.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import pe.hnc.contact_manager.dto.ContactCreateDTO;
import pe.hnc.contact_manager.dto.ContactUpdateDTO;
import pe.hnc.contact_manager.models.Contact;
import pe.hnc.contact_manager.models.Role;
import pe.hnc.contact_manager.models.User;
import pe.hnc.contact_manager.repository.ContactRepository;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ContactServiceTest {

    @TempDir
    Path tempDirectory;

    @Mock
    private ContactRepository contactRepository;

    private ContactService contactService;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        contactService = new ContactService(
                contactRepository,
                tempDirectory.toString()
        );
    }

    @AfterEach
    void tearDown() throws Exception {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
        mocks.close();
    }

    // --------------------------------------------------
    // HELPERS
    // --------------------------------------------------

    private User createUser(Role role) {
        User user = new User();
        user.setEnabled(true);
        user.setRole(role);
        return user;
    }

    private ContactCreateDTO createDTO() {
        return new ContactCreateDTO(
                "Luis",
                "Ramirez",
                "12345678",
                List.of("987654321"),
                List.of("luis@example.com")
        );
    }

    private ContactUpdateDTO updateDTO() {
        return new ContactUpdateDTO(
                "Luis Actualizado",
                "Ramirez Actualizado",
                List.of("912345678"),
                List.of("nuevo@example.com")
        );
    }

    private Contact createContact() {
        Contact contact = new Contact();
        contact.setFirstName("Luis");
        contact.setLastName("Ramirez");
        contact.setDni("12345678");
        contact.setPhotoPath("old-photo.jpg");
        return contact;
    }

    private byte[] createImage(String format, int width, int height)
            throws IOException {

        BufferedImage image = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_RGB
        );

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, format, output);
        image.flush();

        return output.toByteArray();
    }

    private MockMultipartFile createJpegPhoto() throws IOException {
        return new MockMultipartFile(
                "photo",
                "profile.jpg",
                "image/jpeg",
                createImage("jpg", 100, 100)
        );
    }

    private MockMultipartFile createPngPhoto() throws IOException {
        return new MockMultipartFile(
                "photo",
                "profile.png",
                "image/png",
                createImage("png", 100, 100)
        );
    }

    private void completeTransaction(int status) {
        TransactionSynchronizationManager
                .getSynchronizations()
                .forEach(sync -> sync.afterCompletion(status));
    }

    private void commitTransaction() {
        TransactionSynchronizationManager
                .getSynchronizations()
                .forEach(TransactionSynchronization::afterCommit);
    }

    // --------------------------------------------------
    // LIST CONTACTS
    // --------------------------------------------------

    @Test
    void listContacts_shouldReturnAllContacts() {
        User actor = createUser(Role.USER);
        Contact contact = createContact();

        when(contactRepository.findAll())
                .thenReturn(List.of(contact));

        List<Contact> result = contactService.listContacts(actor);

        assertEquals(1, result.size());
        assertSame(contact, result.get(0));

        verify(contactRepository).findAll();
    }

    @Test
    void searchContacts_shouldReturnMatchingResultsForRegularUser() {
        User actor = createUser(Role.USER);
        Contact contact = createContact();
        when(contactRepository
                .findByDniContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        "ada", "ada", "ada"
                ))
                .thenReturn(List.of(contact));

        assertEquals(List.of(contact), contactService.searchContacts(" ada ", actor));
        verify(contactRepository)
                .findByDniContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        "ada", "ada", "ada"
                );
    }

    @Test
    void listContacts_shouldRejectDisabledUser() {
        User actor = createUser(Role.USER);
        actor.setEnabled(false);

        assertThrows(
                SecurityException.class,
                () -> contactService.listContacts(actor)
        );

        verifyNoInteractions(contactRepository);
    }

    @Test
    void createContact_shouldAllowRegularUserToAddToSharedDirectory() throws IOException {
        User actor = createUser(Role.USER);
        when(contactRepository.existsByDni("12345678")).thenReturn(false);
        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        TransactionSynchronizationManager.initSynchronization();

        try {
            Contact result = contactService.createContact(createDTO(), createJpegPhoto(), actor);
            assertSame(actor, result.getCreatedBy());
            assertEquals("Luis", result.getFirstName());
            verify(contactRepository).save(any(Contact.class));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    // --------------------------------------------------
    // FIND BY ID
    // --------------------------------------------------

    @Test
    void findById_shouldReturnContact() {
        User actor = createUser(Role.USER);
        Contact contact = createContact();

        when(contactRepository.findById(1L))
                .thenReturn(Optional.of(contact));

        Contact result = contactService.findById(1L, actor);

        assertSame(contact, result);
        verify(contactRepository).findById(1L);
    }

    @Test
    void findById_shouldThrowWhenContactDoesNotExist() {
        User actor = createUser(Role.USER);

        when(contactRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> contactService.findById(99L, actor)
        );
    }

    // --------------------------------------------------
    // FIND BY DNI
    // --------------------------------------------------

    @Test
    void findByDni_shouldReturnContactWhenFound() {
        User actor = createUser(Role.USER);
        Contact contact = createContact();

        when(contactRepository.findByDni("12345678"))
                .thenReturn(Optional.of(contact));

        Optional<Contact> result =
                contactService.findByDni("12345678", actor);

        assertTrue(result.isPresent());
        assertSame(contact, result.get());
    }

    @Test
    void findByDni_shouldReturnEmptyWhenNotFound() {
        User actor = createUser(Role.USER);

        when(contactRepository.findByDni("12345678"))
                .thenReturn(Optional.empty());

        Optional<Contact> result =
                contactService.findByDni("12345678", actor);

        assertTrue(result.isEmpty());
    }

    // --------------------------------------------------
    // EXISTS BY DNI
    // --------------------------------------------------

    @Test
    void existsByDni_shouldReturnTrueWhenExists() {
        User actor = createUser(Role.USER);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(true);

        assertTrue(contactService.existsByDni("12345678", actor));
    }

    @Test
    void existsByDni_shouldReturnFalseWhenNotExists() {
        User actor = createUser(Role.USER);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(false);

        assertFalse(contactService.existsByDni("12345678", actor));
    }

    // --------------------------------------------------
    // CREATE CONTACT
    // --------------------------------------------------

    @Test
    void createContact_shouldSaveContactWithValidJpgPhoto()
            throws IOException {

        User actor = createUser(Role.ADMIN);

        MockMultipartFile photo = createJpegPhoto();

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(false);

        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionSynchronizationManager.initSynchronization();

        try {
            Contact result = contactService.createContact(
                    createDTO(),
                    photo,
                    actor
            );

            assertNotNull(result);
            assertEquals("Luis", result.getFirstName());
            assertEquals("Ramirez", result.getLastName());
            assertEquals("12345678", result.getDni());
            assertSame(actor, result.getCreatedBy());

            assertEquals(1, result.getPhones().size());
            assertEquals(1, result.getEmails().size());

            assertNotNull(result.getPhotoPath());
            assertTrue(Files.exists(
                    tempDirectory.resolve(result.getPhotoPath())
            ));

            verify(contactRepository).save(any(Contact.class));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void createContact_shouldRejectDuplicateDni() {
        User actor = createUser(Role.ADMIN);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> contactService.createContact(
                        createDTO(),
                        null,
                        actor
                )
        );

        verify(contactRepository).existsByDni("12345678");
        verify(contactRepository, never()).save(any(Contact.class));
    }

    @Test
    void createContact_shouldRejectNullUser() {
        assertThrows(
                SecurityException.class,
                () -> contactService.createContact(
                        createDTO(),
                        null,
                        null
                )
        );

        verifyNoInteractions(contactRepository);
    }

    @Test
    void createContact_shouldRejectDisabledUser() {
        User actor = createUser(Role.ADMIN);
        actor.setEnabled(false);

        assertThrows(
                SecurityException.class,
                () -> contactService.createContact(
                        createDTO(),
                        null,
                        actor
                )
        );

        verifyNoInteractions(contactRepository);
    }

    @Test
    void createContact_shouldRejectUserWithoutRole() {
        User actor = createUser(Role.USER);
        actor.setRole(null);

        assertThrows(
                SecurityException.class,
                () -> contactService.createContact(
                        createDTO(),
                        null,
                        actor
                )
        );

        verifyNoInteractions(contactRepository);
    }

    @Test
    void createContact_shouldRejectNullDto() {
        User actor = createUser(Role.ADMIN);

        assertThrows(
                NullPointerException.class,
                () -> contactService.createContact(
                        null,
                        null,
                        actor
                )
        );
    }

    @Test
    void createContact_shouldRejectMissingPhoto() {
        User actor = createUser(Role.ADMIN);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> contactService.createContact(
                        createDTO(),
                        null,
                        actor
                )
        );

        verify(contactRepository, never()).save(any(Contact.class));
    }

    @Test
    void createContact_shouldRejectDuplicateEmailsWithinContact() {
        ContactCreateDTO dto = new ContactCreateDTO(
                "Luis", "Ramirez", "12345678", List.of("987654321"),
                List.of("person@example.com", " Person@example.com ")
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> contactService.createContact(dto, null, createUser(Role.ADMIN))
        );

        assertTrue(exception.getMessage().contains("No repitas direcciones de correo"));
        verifyNoInteractions(contactRepository);
    }

    @Test
    void createContact_shouldRejectUnsupportedPhotoFormat() {
        User actor = createUser(Role.ADMIN);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(false);

        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "document.txt",
                "text/plain",
                "not an image".getBytes()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> contactService.createContact(
                        createDTO(),
                        photo,
                        actor
                )
        );
    }

    @Test
    void createContact_shouldRejectPhotoLargerThan2Mb() {
        User actor = createUser(Role.ADMIN);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(false);

        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "large.jpg",
                "image/jpeg",
                new byte[2 * 1024 * 1024 + 1]
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> contactService.createContact(
                        createDTO(),
                        photo,
                        actor
                )
        );
    }

    @Test
    void createContact_shouldRejectCorruptJpeg() {
        User actor = createUser(Role.ADMIN);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(false);

        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "corrupt.jpg",
                "image/jpeg",
                new byte[]{
                        (byte) 0xFF,
                        (byte) 0xD8,
                        (byte) 0xFF,
                        0x00,
                        0x01
                }
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> contactService.createContact(
                        createDTO(),
                        photo,
                        actor
                )
        );
    }

    @Test
    void createContact_shouldRejectImageWithExcessiveDimensions()
            throws IOException {

        User actor = createUser(Role.ADMIN);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(false);

        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "large-dimensions.png",
                "image/png",
                createImage("png", 4097, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> contactService.createContact(
                        createDTO(),
                        photo,
                        actor
                )
        );
    }

    @Test
    void createContact_shouldAcceptValidPngPhoto()
            throws IOException {

        User actor = createUser(Role.ADMIN);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(false);

        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionSynchronizationManager.initSynchronization();

        try {
            Contact result = contactService.createContact(
                    createDTO(),
                    createPngPhoto(),
                    actor
            );

            assertTrue(result.getPhotoPath().endsWith(".png"));
            assertTrue(Files.exists(
                    tempDirectory.resolve(result.getPhotoPath())
            ));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void createContact_shouldDeletePhotoAfterRollback()
            throws IOException {

        User actor = createUser(Role.ADMIN);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(false);

        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionSynchronizationManager.initSynchronization();

        try {
            Contact result = contactService.createContact(
                    createDTO(),
                    createJpegPhoto(),
                    actor
            );

            Path storedPhoto =
                    tempDirectory.resolve(result.getPhotoPath());

            assertTrue(Files.exists(storedPhoto));

            completeTransaction(
                    TransactionSynchronization.STATUS_ROLLED_BACK
            );

            assertFalse(Files.exists(storedPhoto));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void createContact_shouldDeletePhotoWhenTransactionIsMissing()
            throws IOException {

        User actor = createUser(Role.ADMIN);

        when(contactRepository.existsByDni("12345678"))
                .thenReturn(false);

        assertThrows(
                IllegalStateException.class,
                () -> contactService.createContact(
                        createDTO(),
                        createJpegPhoto(),
                        actor
                )
        );

        try (var files = Files.list(tempDirectory)) {
            assertEquals(0, files.count());
        }

        verify(contactRepository, never()).save(any(Contact.class));
    }

    // --------------------------------------------------
    // UPDATE CONTACT
    // --------------------------------------------------

    @Test
    void updateContact_shouldUpdateDataWithoutNewPhoto() {
        User actor = createUser(Role.ADMIN);
        Contact contact = createContact();

        when(contactRepository.findById(1L))
                .thenReturn(Optional.of(contact));

        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Contact result = contactService.updateContact(
                1L,
                updateDTO(),
                null,
                actor
        );

        assertEquals("Luis Actualizado", result.getFirstName());
        assertEquals("Ramirez Actualizado", result.getLastName());
        assertSame(actor, result.getUpdatedBy());

        assertEquals(1, result.getPhones().size());
        assertEquals(1, result.getEmails().size());

        assertEquals("old-photo.jpg", result.getPhotoPath());

        verify(contactRepository).save(contact);
    }

    @Test
    void updateContact_shouldRejectNonexistentContact() {
        User actor = createUser(Role.ADMIN);

        when(contactRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> contactService.updateContact(
                        99L,
                        updateDTO(),
                        null,
                        actor
                )
        );

        verify(contactRepository, never()).save(any(Contact.class));
    }

    @Test
    void updateContact_shouldRejectNullUser() {
        assertThrows(
                SecurityException.class,
                () -> contactService.updateContact(
                        1L,
                        updateDTO(),
                        null,
                        null
                )
        );

        verifyNoInteractions(contactRepository);
    }

    @Test
    void updateContact_shouldRejectNullDto() {
        User actor = createUser(Role.ADMIN);

        assertThrows(
                NullPointerException.class,
                () -> contactService.updateContact(
                        1L,
                        null,
                        null,
                        actor
                )
        );

        verifyNoInteractions(contactRepository);
    }

    @Test
    void updateContact_shouldReplacePhotoAndDeletePreviousAfterCommit()
            throws IOException {

        User actor = createUser(Role.ADMIN);
        Contact contact = createContact();

        Path previousPhoto = tempDirectory.resolve("old-photo.jpg");
        Files.writeString(previousPhoto, "previous photo");

        when(contactRepository.findById(1L))
                .thenReturn(Optional.of(contact));

        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionSynchronizationManager.initSynchronization();

        try {
            Contact result = contactService.updateContact(
                    1L,
                    updateDTO(),
                    createJpegPhoto(),
                    actor
            );

            Path newPhoto =
                    tempDirectory.resolve(result.getPhotoPath());

            assertNotEquals("old-photo.jpg", result.getPhotoPath());
            assertTrue(Files.exists(newPhoto));
            assertTrue(Files.exists(previousPhoto));

            commitTransaction();

            assertTrue(Files.exists(newPhoto));
            assertFalse(Files.exists(previousPhoto));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void updateContact_shouldDeleteNewPhotoAfterRollback()
            throws IOException {

        User actor = createUser(Role.ADMIN);
        Contact contact = createContact();

        when(contactRepository.findById(1L))
                .thenReturn(Optional.of(contact));

        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionSynchronizationManager.initSynchronization();

        try {
            Contact result = contactService.updateContact(
                    1L,
                    updateDTO(),
                    createJpegPhoto(),
                    actor
            );

            Path newPhoto =
                    tempDirectory.resolve(result.getPhotoPath());

            assertTrue(Files.exists(newPhoto));

            completeTransaction(
                    TransactionSynchronization.STATUS_ROLLED_BACK
            );

            assertFalse(Files.exists(newPhoto));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void updateContact_shouldAllowRegularUserToEditSharedContact() {
        User actor = createUser(Role.USER);
        Contact contact = createContact();
        when(contactRepository.findById(1L)).thenReturn(Optional.of(contact));
        when(contactRepository.save(any(Contact.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Contact result = contactService.updateContact(1L, updateDTO(), null, actor);

        assertEquals("Luis Actualizado", result.getFirstName());
        assertSame(actor, result.getUpdatedBy());
        verify(contactRepository).save(contact);
    }

    // --------------------------------------------------
    // DELETE CONTACT
    // --------------------------------------------------

    @Test
    void deleteContact_shouldDeleteContactAndPhotoAfterCommit()
            throws IOException {

        User actor = createUser(Role.ADMIN);
        Contact contact = createContact();

        Path photo = tempDirectory.resolve("old-photo.jpg");
        Files.writeString(photo, "photo");

        when(contactRepository.findById(1L))
                .thenReturn(Optional.of(contact));

        TransactionSynchronizationManager.initSynchronization();

        try {
            contactService.deleteContact(1L, actor);

            verify(contactRepository).delete(contact);
            assertTrue(Files.exists(photo));

            commitTransaction();

            assertFalse(Files.exists(photo));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void deleteContact_shouldRejectRegularUser() {
        User actor = createUser(Role.USER);

        assertThrows(
                SecurityException.class,
                () -> contactService.deleteContact(1L, actor)
        );

        verifyNoInteractions(contactRepository);
    }

    @Test
    void deleteContact_shouldRejectNullUser() {
        assertThrows(
                SecurityException.class,
                () -> contactService.deleteContact(1L, null)
        );

        verifyNoInteractions(contactRepository);
    }

    @Test
    void deleteContact_shouldRejectDisabledAdministrator() {
        User actor = createUser(Role.ADMIN);
        actor.setEnabled(false);

        assertThrows(
                SecurityException.class,
                () -> contactService.deleteContact(1L, actor)
        );

        verifyNoInteractions(contactRepository);
    }

    @Test
    void deleteContact_shouldRejectNonexistentContact() {
        User actor = createUser(Role.ADMIN);

        when(contactRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> contactService.deleteContact(99L, actor)
        );

        verify(contactRepository, never()).delete(any(Contact.class));
    }
}
