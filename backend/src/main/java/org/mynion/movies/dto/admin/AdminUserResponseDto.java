package org.mynion.movies.dto.admin;

import org.mynion.movies.enums.UserRole;

import java.time.Instant;

public record AdminUserResponseDto(
        Long id,
        String username,
        String email,
        UserRole role,
        Instant createdAt,
        boolean banned
) {
}