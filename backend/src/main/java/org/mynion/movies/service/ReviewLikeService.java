package org.mynion.movies.service;

import org.mynion.movies.dto.review.ReviewLikeResponseDto;
import org.mynion.movies.entity.Review;
import org.mynion.movies.enums.Visibility;
import org.mynion.movies.exception.ReviewNotFoundException;
import org.mynion.movies.repository.ReviewLikeRepository;
import org.mynion.movies.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewLikeService {

    private final ReviewLikeRepository reviewLikeRepository;
    private final ReviewRepository reviewRepository;

    public ReviewLikeService(
            ReviewLikeRepository reviewLikeRepository,
            ReviewRepository reviewRepository
    ) {
        this.reviewLikeRepository = reviewLikeRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional
    public ReviewLikeResponseDto likeReview(
            Long reviewId,
            Long userId
    ) {
        validatePublicReview(reviewId);

        reviewLikeRepository.addLike(reviewId, userId);

        return buildResponse(reviewId, userId);
    }

    @Transactional
    public ReviewLikeResponseDto unlikeReview(
            Long reviewId,
            Long userId
    ) {
        validatePublicReview(reviewId);

        reviewLikeRepository.deleteByReviewIdAndUserId(
                reviewId,
                userId
        );

        return buildResponse(reviewId, userId);
    }

    @Transactional(readOnly = true)
    public ReviewLikeResponseDto getLikes(
            Long reviewId,
            Long userId
    ) {
        validatePublicReview(reviewId);

        return buildResponse(reviewId, userId);
    }

    private ReviewLikeResponseDto buildResponse(
            Long reviewId,
            Long userId
    ) {
        long likesCount =
                reviewLikeRepository.countByReviewId(reviewId);

        boolean likedByCurrentUser = userId != null
                && reviewLikeRepository.existsByReviewIdAndUserId(
                reviewId,
                userId
        );

        return new ReviewLikeResponseDto(
                likesCount,
                likedByCurrentUser
        );
    }

    private void validatePublicReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(ReviewNotFoundException::new);

        if (review.getVisibility() != Visibility.PUBLIC) {
            throw new ReviewNotFoundException();
        }
    }
}