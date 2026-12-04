package org.mynion.movies.service;

import org.mynion.movies.dto.review.CreateReviewRequestDto;
import org.mynion.movies.dto.review.UpdateReviewRequestDto;
import org.mynion.movies.dto.review.ReviewResponseDto;
import org.mynion.movies.entity.MediaItem;
import org.mynion.movies.entity.Review;
import org.mynion.movies.entity.User;
import org.mynion.movies.enums.MediaType;
import org.mynion.movies.enums.Visibility;
import org.mynion.movies.exception.ReviewAccessDeniedException;
import org.mynion.movies.exception.ReviewAlreadyExistsException;
import org.mynion.movies.exception.ReviewNotFoundException;
import org.mynion.movies.exception.UserNotFoundException;
import org.mynion.movies.mapper.ReviewMapper;
import org.mynion.movies.repository.ReviewRepository;
import org.mynion.movies.repository.ReviewLikeRepository;
import org.mynion.movies.repository.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.mynion.movies.repository.CommentRepository;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepo userRepo;
    private final MediaItemService mediaItemService;
    private final ReviewMapper reviewMapper;
    private final ReviewLikeRepository reviewLikeRepository;
    private final CommentRepository commentRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            UserRepo userRepo,
            MediaItemService mediaItemService,
            ReviewMapper reviewMapper,
            ReviewLikeRepository reviewLikeRepository,
            CommentRepository commentRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.userRepo = userRepo;
        this.mediaItemService = mediaItemService;
        this.reviewMapper = reviewMapper;
        this.reviewLikeRepository = reviewLikeRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional
    public ReviewResponseDto createReview(
            CreateReviewRequestDto request,
            Long userId
    ) {
        User user = userRepo.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        MediaItem mediaItem = mediaItemService.findOrCreate(
                request.mediaType(),
                request.tmdbId(),
                request.seasonNumber(),
                request.episodeNumber()
        );

        if (reviewRepository.existsByUserIdAndMediaItemId(
                userId, mediaItem.getId()
        )) {
            throw new ReviewAlreadyExistsException();
        }

        Review review = new Review();
        review.setUser(user);
        review.setMediaItem(mediaItem);
        review.setTitle(request.title());
        review.setContent(request.content());
        review.setVisibility(request.visibility());

        Review saved = reviewRepository.saveAndFlush(review);

        return buildResponse(saved, userId);
    }

    @Transactional(readOnly = true)
    public ReviewResponseDto getReview(
            Long reviewId,
            Long userId
    ) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(ReviewNotFoundException::new);

        if (review.getVisibility() == Visibility.PRIVATE
                && !review.getUser().getId().equals(userId)) {
            throw new ReviewNotFoundException();
        }

        return buildResponse(review, userId);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponseDto> getUserReviews(Long userId) {
        return reviewRepository.findByUserId(userId)
                .stream()
                .map(review -> buildResponse(review, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponseDto> getMediaReviews(
            MediaType mediaType,
            Long tmdbId,
            Integer seasonNumber,
            Integer episodeNumber,
            Long userId
    ) {
        return mediaItemService
                .findExisting(
                        mediaType,
                        tmdbId,
                        seasonNumber,
                        episodeNumber
                )
                .map(item -> reviewRepository
                        .findByMediaItemIdAndVisibility(
                                item.getId(),
                                Visibility.PUBLIC
                        )
                        .stream()
                        .map(review -> buildResponse(review, userId))
                        .toList())
                .orElse(List.of());
    }

    @Transactional
    public ReviewResponseDto updateReview(
            Long reviewId,
            UpdateReviewRequestDto request,
            Long userId
    ) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(ReviewNotFoundException::new);

        if (!review.getUser().getId().equals(userId)) {
            throw new ReviewAccessDeniedException();
        }

        review.setTitle(request.title());
        review.setContent(request.content());
        review.setVisibility(request.visibility());

        reviewRepository.flush();

        return buildResponse(review, userId);
    }

    @Transactional
    public void deleteReview(Long reviewId, Long userId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(ReviewNotFoundException::new);

        if (!review.getUser().getId().equals(userId)) {
            throw new ReviewAccessDeniedException();
        }

        reviewRepository.delete(review);
    }

    private ReviewResponseDto buildResponse(
            Review review,
            Long userId
    ) {
        if (review.getVisibility() == Visibility.PRIVATE) {
            return reviewMapper.toDto(review, 0, false, 0);
        }

        long likesCount =
                reviewLikeRepository.countByReviewId(review.getId());

        boolean likedByCurrentUser = userId != null
                && reviewLikeRepository.existsByReviewIdAndUserId(
                review.getId(),
                userId
        );

        long commentsCount =
                commentRepository.countByReviewId(review.getId());

        return reviewMapper.toDto(
                review,
                likesCount,
                likedByCurrentUser,
                commentsCount
        );
    }

    @Transactional(readOnly = true)
    public List<ReviewResponseDto> getAdminReviews(
            String query,
            Long adminId
    ) {
        List<Review> reviews;

        if (query == null || query.isBlank()) {
            reviews = reviewRepository
                    .findByVisibilityOrderByCreatedAtDesc(
                            Visibility.PUBLIC
                    );
        } else {
            reviews = reviewRepository
                    .findByVisibilityAndContentContainingIgnoreCaseOrderByCreatedAtDesc(
                            Visibility.PUBLIC,
                            query.trim()
                    );
        }

        return reviews.stream()
                .map(review -> buildResponse(review, adminId))
                .toList();
    }

    @Transactional
    public void deleteReviewAsAdmin(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(ReviewNotFoundException::new);

        if (review.getVisibility() != Visibility.PUBLIC) {
            throw new ReviewNotFoundException();
        }

        reviewRepository.delete(review);
    }
}