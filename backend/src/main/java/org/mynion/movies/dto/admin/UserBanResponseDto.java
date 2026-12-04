package org.mynion.movies.dto.admin;

import java.time.Instant;

public record UserBanResponseDto(Long id, Long userId, Long adminId,
        String adminUsername, String reason, Instant createdAt, Instant expiresAt,
        Instant revokedAt, Long revokedById, boolean active) {}
