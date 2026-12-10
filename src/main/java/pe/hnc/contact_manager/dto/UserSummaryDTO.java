package pe.hnc.contact_manager.dto;

import pe.hnc.contact_manager.models.Role;

import java.time.LocalDateTime;

public record UserSummaryDTO(Long id, String username, Role role, boolean enabled, LocalDateTime createdAt) {
}
