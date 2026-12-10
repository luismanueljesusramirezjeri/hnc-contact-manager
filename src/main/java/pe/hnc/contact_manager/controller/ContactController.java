package pe.hnc.contact_manager.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.hnc.contact_manager.dto.ContactCreateDTO;
import pe.hnc.contact_manager.dto.ContactUpdateDTO;
import pe.hnc.contact_manager.models.Contact;
import pe.hnc.contact_manager.models.User;
import pe.hnc.contact_manager.service.ContactService;
import pe.hnc.contact_manager.service.UserService;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Controller
public class ContactController {

    private final ContactService contactService;
    private final UserService userService;
    private final Path photoStorageDirectory;

    public ContactController(
            ContactService contactService,
            UserService userService,
            @Value("${app.upload.contact-photos-dir}") String photoStorageDirectory
    ) {
        this.contactService = contactService;
        this.userService = userService;
        this.photoStorageDirectory = Paths.get(photoStorageDirectory).toAbsolutePath().normalize();
    }

    @GetMapping("/contacts")
    public String list(
            @RequestParam(required = false) String q,
            Authentication authentication,
            Model model
    ) {
        model.addAttribute("contacts", contactService.searchContacts(q, authenticatedUser(authentication)));
        model.addAttribute("query", q == null ? "" : q);
        model.addAttribute("isAdmin", isAdmin(authentication));
        return "contacts/list";
    }

    @GetMapping("/contacts/new")
    public String createForm(Model model) {
        model.addAttribute("contact", new ContactCreateDTO("", "", "", List.of(""), List.of("")));
        model.addAttribute("formTitle", "Nuevo contacto");
        model.addAttribute("formAction", "/contacts");
        return "contacts/form";
    }

    @PostMapping("/contacts")
    public String create(
            @Valid @ModelAttribute("contact") ContactCreateDTO contact,
            BindingResult bindingResult,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepareCreateForm(model);
            return "contacts/form";
        }
        try {
            contactService.createContact(contact, photo, authenticatedUser(authentication));
            redirectAttributes.addFlashAttribute("successMessage", "Contacto creado correctamente.");
            return "redirect:/contacts";
        } catch (IllegalArgumentException exception) {
            applyContactError(exception, bindingResult, model);
            prepareCreateForm(model);
            return "contacts/form";
        } catch (UncheckedIOException exception) {
            model.addAttribute("photoError", "No se pudo guardar la fotografía. Inténtalo nuevamente.");
            prepareCreateForm(model);
            return "contacts/form";
        }
    }

    @GetMapping("/contacts/{id}/edit")
    public String editForm(@PathVariable Long id, Authentication authentication, Model model) {
        Contact contact = findContact(id, authentication);
        ContactUpdateDTO updateDTO = new ContactUpdateDTO(
                contact.getFirstName(),
                contact.getLastName(),
                contact.getPhones().stream().map(phone -> phone.getPhone()).toList(),
                contact.getEmails().stream().map(email -> email.getEmail()).toList()
        );
        model.addAttribute("contact", updateDTO);
        model.addAttribute("contactId", id);
        model.addAttribute("formTitle", "Editar contacto");
        model.addAttribute("formAction", "/contacts/" + id);
        model.addAttribute("photoPath", contact.getPhotoPath());
        model.addAttribute("existingDni", contact.getDni());
        return "contacts/form";
    }

    @PostMapping("/contacts/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("contact") ContactUpdateDTO contact,
            BindingResult bindingResult,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepareUpdateForm(id, authentication, model, contact);
            return "contacts/form";
        }
        try {
            contactService.updateContact(id, contact, photo, authenticatedUser(authentication));
            redirectAttributes.addFlashAttribute("successMessage", "Contacto actualizado correctamente.");
            return "redirect:/contacts/" + id;
        } catch (IllegalArgumentException exception) {
            applyContactError(exception, bindingResult, model);
            prepareUpdateForm(id, authentication, model, contact);
            return "contacts/form";
        } catch (UncheckedIOException exception) {
            model.addAttribute("photoError", "No se pudo guardar la fotografía. Inténtalo nuevamente.");
            prepareUpdateForm(id, authentication, model, contact);
            return "contacts/form";
        } catch (jakarta.persistence.EntityNotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found");
        }
    }

    @GetMapping("/contacts/{id}")
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        Contact contact = findContact(id, authentication);
        model.addAttribute("contact", contact);
        model.addAttribute("isAdmin", isAdmin(authentication));
        return "contacts/detail";
    }

    @PostMapping("/contacts/{id}/delete")
    public String delete(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            contactService.deleteContact(id, authenticatedUser(authentication));
            redirectAttributes.addFlashAttribute("successMessage", "Contacto eliminado correctamente.");
            return "redirect:/contacts";
        } catch (SecurityException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No autorizado para eliminar contactos");
        } catch (jakarta.persistence.EntityNotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found");
        }
    }

    @GetMapping("/contacts/photos/{filename}")
    public ResponseEntity<Resource> photo(@PathVariable String filename) {
        String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        MediaType mediaType = switch (extension) {
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "webp" -> MediaType.parseMediaType("image/webp");
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
        try {
            UUID.fromString(filename.substring(0, filename.lastIndexOf('.')));
            Path photoPath = photoStorageDirectory.resolve(filename).normalize();
            if (!photoPath.startsWith(photoStorageDirectory) || !Files.isRegularFile(photoPath)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            Resource resource = new UrlResource(photoPath.toUri());
            return ResponseEntity.ok().contentType(mediaType).body(resource);
        } catch (IllegalArgumentException | IOException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private Contact findContact(Long id, Authentication authentication) {
        try {
            return contactService.findById(id, authenticatedUser(authentication));
        } catch (jakarta.persistence.EntityNotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found");
        }
    }

    private User authenticatedUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authenticated user no longer exists"));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private void prepareCreateForm(Model model) {
        model.addAttribute("formTitle", "Nuevo contacto");
        model.addAttribute("formAction", "/contacts");
    }

    private void prepareUpdateForm(Long id, Authentication authentication, Model model, ContactUpdateDTO contact) {
        Contact existing = findContact(id, authentication);
        model.addAttribute("contact", contact);
        model.addAttribute("contactId", id);
        model.addAttribute("formTitle", "Editar contacto");
        model.addAttribute("formAction", "/contacts/" + id);
        model.addAttribute("photoPath", existing.getPhotoPath());
        model.addAttribute("existingDni", existing.getDni());
    }

    private void applyContactError(IllegalArgumentException exception, BindingResult bindingResult, Model model) {
        String message = exception.getMessage();
        if (message != null && message.contains("DNI")) {
            bindingResult.rejectValue("dni", "duplicate", message);
        } else if (message != null && message.contains("fotografía")) {
            model.addAttribute("photoError", message);
        } else {
            model.addAttribute("formError", "No se pudo guardar el contacto. Revisa los datos e inténtalo nuevamente.");
        }
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Void> forbiddenServiceOperation() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
}
