package org.mynion.movies.dto.report;

import org.mynion.movies.enums.ReportStatus;

import java.time.Instant;

public record AdminReportResponseDto(
        Long id,
        Long userId,
        String username,
        String content,
        ReportStatus status,
        Instant createdAt,

        Long reviewId,
        String reviewTitle,
        String reviewContent,

        Long reviewAuthorId,
        String reviewAuthorUsername,

        Long mediaItemId,
        String mediaTitle
) {
}