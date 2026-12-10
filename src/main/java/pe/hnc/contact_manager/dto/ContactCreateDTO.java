package pe.hnc.contact_manager.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public record ContactCreateDTO(
        @NotBlank(message = "El nombre es obligatorio")
        @Pattern(regexp = "^(?:$|(?=.{2,50}$)[\\p{L}][\\p{L}\\p{M}]*(?:[ '\\u2019-][\\p{L}][\\p{L}\\p{M}]*)*)$",
                message = "El nombre debe tener entre 2 y 50 caracteres y solo puede contener letras, espacios, guiones y apóstrofes")
        String firstName,
        @NotBlank(message = "El apellido es obligatorio")
        @Pattern(regexp = "^(?:$|(?=.{2,50}$)[\\p{L}][\\p{L}\\p{M}]*(?:[ '\\u2019-][\\p{L}][\\p{L}\\p{M}]*)*)$",
                message = "El apellido debe tener entre 2 y 50 caracteres y solo puede contener letras, espacios, guiones y apóstrofes")
        String lastName,
        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "^\\d{8}$", message = "El DNI debe contener exactamente 8 dígitos")
        String dni,
        @NotEmpty(message = "Agrega al menos un teléfono")
        List<@NotBlank(message = "El teléfono es obligatorio")
                @Pattern(regexp = "^9\\d{8}$", message = "El teléfono debe tener 9 dígitos y comenzar con 9") String> phones,
        @NotEmpty(message = "Agrega al menos un correo electrónico")
        List<@NotBlank(message = "El correo electrónico es obligatorio")
                @Email(message = "Ingresa una dirección de correo electrónico válida")
                @Size(max = 254, message = "El correo electrónico no puede superar los 254 caracteres") String> emails
) {
    @AssertTrue(message = "No repitas direcciones de correo en el mismo contacto")
    public boolean isEmailsUnique() {
        return emails == null || emails.stream()
                .filter(email -> email != null)
                .map(email -> email.trim().toLowerCase(Locale.ROOT))
                .allMatch(new HashSet<>()::add);
    }
}
