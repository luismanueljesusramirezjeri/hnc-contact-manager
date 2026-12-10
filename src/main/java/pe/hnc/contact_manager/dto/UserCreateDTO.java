package pe.hnc.contact_manager.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record UserCreateDTO(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Size(min = 8) String password
) {
    @AssertTrue(message = "Password must not exceed 72 bytes when encoded as UTF-8")
    public boolean isPasswordWithinBcryptByteLimit() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
