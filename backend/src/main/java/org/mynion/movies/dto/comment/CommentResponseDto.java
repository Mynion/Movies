package org.mynion.movies.dto.comment;

import java.time.Instant;

public record CommentResponseDto(
        Long id,
        Long reviewId,
        Long userId,
        String username,
        String content,
        Instant createdAt
) {
}