package pe.hnc.contact_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UserUpdateDTO(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Pattern(regexp = "^[\\p{L}\\p{N}._-]{3,30}$",
                message = "El nombre de usuario debe tener entre 3 y 30 caracteres y solo puede contener letras, números, puntos, guiones y guiones bajos")
        String username
) {
}
