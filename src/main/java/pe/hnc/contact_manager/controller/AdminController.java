package pe.hnc.contact_manager.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.hnc.contact_manager.dto.UserCreateDTO;
import pe.hnc.contact_manager.dto.UserPasswordResetDTO;
import pe.hnc.contact_manager.dto.UserSummaryDTO;
import pe.hnc.contact_manager.dto.UserUpdateDTO;
import pe.hnc.contact_manager.models.User;
import pe.hnc.contact_manager.service.UserService;

@Controller
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/admin/users")
    public String users(Authentication authentication, Model model) {
        model.addAttribute("users", userService.listUsers(actor(authentication)));
        return "admin/users";
    }

    @GetMapping("/admin/users/new")
    public String createForm(Model model) {
        model.addAttribute("user", new UserCreateDTO("", ""));
        return "admin/user-form";
    }

    @PostMapping("/admin/users")
    public String create(
            @Valid @ModelAttribute("user") UserCreateDTO user,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "admin/user-form";
        }
        try {
            userService.registerUser(user, actor(authentication));
            redirectAttributes.addFlashAttribute("successMessage", "Usuario registrado correctamente.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException exception) {
            bindingResult.rejectValue("username", "duplicate", exception.getMessage());
            return "admin/user-form";
        } catch (DataIntegrityViolationException exception) {
            bindingResult.rejectValue("username", "duplicate", "Ese nombre de usuario ya está en uso");
            return "admin/user-form";
        }
    }

    @GetMapping("/admin/users/{id}/edit")
    public String editForm(@PathVariable Long id, Authentication authentication, Model model) {
        UserSummaryDTO user = userService.findEditableUser(id, actor(authentication));
        model.addAttribute("user", new UserUpdateDTO(user.username()));
        model.addAttribute("account", user);
        return "admin/user-edit";
    }

    @PostMapping("/admin/users/{id}")
    public String updateUsername(
            @PathVariable Long id,
            @Valid @ModelAttribute("user") UserUpdateDTO user,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("account", userService.findEditableUser(id, actor(authentication)));
            return "admin/user-edit";
        }
        try {
            userService.updateUsername(id, user, actor(authentication));
            redirectAttributes.addFlashAttribute("successMessage", "Nombre de usuario actualizado correctamente.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException exception) {
            bindingResult.rejectValue("username", "duplicate", exception.getMessage());
            model.addAttribute("account", userService.findEditableUser(id, actor(authentication)));
            return "admin/user-edit";
        } catch (DataIntegrityViolationException exception) {
            bindingResult.rejectValue("username", "duplicate", "Ese nombre de usuario ya está en uso");
            model.addAttribute("account", userService.findEditableUser(id, actor(authentication)));
            return "admin/user-edit";
        }
    }

    @GetMapping("/admin/users/{id}/password")
    public String passwordForm(@PathVariable Long id, Authentication authentication, Model model) {
        model.addAttribute("account", userService.findEditableUser(id, actor(authentication)));
        model.addAttribute("passwordForm", new UserPasswordResetDTO(""));
        return "admin/user-password";
    }

    @PostMapping("/admin/users/{id}/password")
    public String resetPassword(
            @PathVariable Long id,
            @Valid @ModelAttribute("passwordForm") UserPasswordResetDTO passwordForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        UserSummaryDTO account = userService.findEditableUser(id, actor(authentication));
        if (bindingResult.hasErrors()) {
            model.addAttribute("account", account);
            return "admin/user-password";
        }
        try {
            userService.resetPassword(id, passwordForm, actor(authentication));
            redirectAttributes.addFlashAttribute("successMessage", "Contraseña restablecida correctamente.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException exception) {
            bindingResult.rejectValue("password", "invalid", "Revisa la contraseña e inténtalo nuevamente.");
            model.addAttribute("account", account);
            return "admin/user-password";
        }
    }

    @PostMapping("/admin/users/{id}/enabled")
    public String setEnabled(
            @PathVariable Long id,
            @RequestParam boolean enabled,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        userService.setUserEnabled(id, enabled, actor(authentication));
        redirectAttributes.addFlashAttribute(
                "successMessage",
                enabled ? "Cuenta habilitada correctamente." : "Cuenta deshabilitada correctamente."
        );
        return "redirect:/admin/users";
    }

    private User actor(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "La cuenta autenticada ya no está disponible"));
    }

    @ExceptionHandler(SecurityException.class)
    public void forbiddenServiceOperation() {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No autorizado para administrar cuentas");
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public void accountNotFound() {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la cuenta solicitada");
    }
}
