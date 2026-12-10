package pe.hnc.contact_manager.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;

import java.nio.charset.StandardCharsets;

public record UserCreateDTO(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @jakarta.validation.constraints.Pattern(regexp = "^(?:\\s*|(?=.{3,30}$)[\\p{L}\\p{N}._-]+)$",
                message = "El nombre de usuario debe tener entre 3 y 30 caracteres y solo puede contener letras, números, puntos, guiones y guiones bajos")
        String username,
        @NotBlank(message = "La contraseña es obligatoria")
        @jakarta.validation.constraints.Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password
) {
    @AssertTrue(message = "La contraseña no puede superar los 72 bytes en UTF-8")
    public boolean isPasswordWithinBcryptByteLimit() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
