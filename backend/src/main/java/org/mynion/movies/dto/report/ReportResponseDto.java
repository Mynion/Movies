package org.mynion.movies.dto.report;

import org.mynion.movies.enums.ReportStatus;

import java.time.Instant;

public record ReportResponseDto(
        Long id,
        Long reviewId,
        Long userId,
        String username,
        String content,
        ReportStatus status,
        Instant createdAt
) {
}