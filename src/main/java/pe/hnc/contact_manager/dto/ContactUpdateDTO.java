package pe.hnc.contact_manager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record ContactUpdateDTO(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotEmpty List<@NotBlank @Pattern(regexp = "9\\d{8}") String> phones,
        @NotEmpty List<@NotBlank @Email String> emails
) {
}
