package org.mynion.movies.dto.review;

public record ReviewLikeResponseDto(
        long likesCount,
        boolean likedByCurrentUser
) {
}