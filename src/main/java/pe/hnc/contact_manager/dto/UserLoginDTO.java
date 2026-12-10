package pe.hnc.contact_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UserLoginDTO(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Pattern(regexp = "^(?:\\s*|(?=.{3,30}$)[\\p{L}\\p{N}._-]+)$",
                message = "El nombre de usuario debe tener entre 3 y 30 caracteres y solo puede contener letras, números, puntos, guiones y guiones bajos")
        String username,
        @NotBlank(message = "La contraseña es obligatoria") String password
) {
}
