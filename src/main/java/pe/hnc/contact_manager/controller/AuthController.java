package pe.hnc.contact_manager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            @RequestParam(required = false) String disabled,
            Model model
    ) {
        if (error != null) {
            model.addAttribute("loginError", "Usuario o contraseña incorrectos.");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "La sesión se cerró correctamente.");
        }
        if (disabled != null) {
            model.addAttribute("disabledError", "Tu cuenta está inactiva. Comunícate con la administración.");
        }
        return "login";
    }
}
