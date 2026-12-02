package org.mynion.movies.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.mynion.movies.dto.review.CreateReviewRequestDto;
import org.mynion.movies.dto.review.ReviewResponseDto;
import org.mynion.movies.dto.review.UpdateReviewRequestDto;
import org.mynion.movies.entity.User;
import org.mynion.movies.enums.MediaType;
import org.mynion.movies.exception.UserNotFoundException;
import org.mynion.movies.repository.UserRepo;
import org.mynion.movies.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.mynion.movies.dto.review.ReviewLikeResponseDto;
import org.mynion.movies.service.ReviewLikeService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.mynion.movies.dto.report.ReportRequestDto;
import org.mynion.movies.dto.report.ReportResponseDto;
import org.mynion.movies.service.ReportService;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@Validated
public class ReviewController {

    private final ReviewService reviewService;
    private final UserRepo userRepo;
    private final ReviewLikeService reviewLikeService;
    private final ReportService reportService;

    public ReviewController(
            ReviewService reviewService,
            UserRepo userRepo,
            ReviewLikeService reviewLikeService,
            ReportService reportService
    ) {
        this.reviewService = reviewService;
        this.userRepo = userRepo;
        this.reviewLikeService = reviewLikeService;
        this.reportService = reportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponseDto createReview(
            @Valid @RequestBody CreateReviewRequestDto request,
            Authentication authentication
    ) {
        return reviewService.createReview(
                request,
                getCurrentUserId(authentication)
        );
    }

    @GetMapping("/me")
    public List<ReviewResponseDto> getMyReviews(
            Authentication authentication
    ) {
        return reviewService.getUserReviews(
                getCurrentUserId(authentication)
        );
    }

    @GetMapping("/media")
    public List<ReviewResponseDto> getMediaReviews(
            @RequestParam MediaType mediaType,
            @RequestParam @Positive Long tmdbId,
            @RequestParam(required = false) @Min(0) Integer seasonNumber,
            @RequestParam(required = false) @Min(1) Integer episodeNumber,
            Authentication authentication
    ) {
        return reviewService.getMediaReviews(
                mediaType,
                tmdbId,
                seasonNumber,
                episodeNumber,
                getOptionalCurrentUserId(authentication)
        );
    }

    @GetMapping("/{id}")
    public ReviewResponseDto getReview(
            @PathVariable @Positive Long id,
            Authentication authentication
    ) {
        return reviewService.getReview(
                id,
                getOptionalCurrentUserId(authentication)
        );
    }

    @PutMapping("/{id}")
    public ReviewResponseDto updateReview(
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateReviewRequestDto request,
            Authentication authentication
    ) {
        return reviewService.updateReview(
                id,
                request,
                getCurrentUserId(authentication)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(
            @PathVariable @Positive Long id,
            Authentication authentication
    ) {
        reviewService.deleteReview(
                id,
                getCurrentUserId(authentication)
        );
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "Wymagane jest zalogowanie."
            );
        }

        User user = userRepo.findByUsername(authentication.getName())
                .orElseThrow(UserNotFoundException::new);

        return user.getId();
    }

    @PutMapping("/{id}/like")
    public ReviewLikeResponseDto likeReview(
            @PathVariable @Positive Long id,
            Authentication authentication
    ) {
        return reviewLikeService.likeReview(
                id,
                getCurrentUserId(authentication)
        );
    }

    @DeleteMapping("/{id}/like")
    public ReviewLikeResponseDto unlikeReview(
            @PathVariable @Positive Long id,
            Authentication authentication
    ) {
        return reviewLikeService.unlikeReview(
                id,
                getCurrentUserId(authentication)
        );
    }

    @GetMapping("/{id}/likes")
    public ReviewLikeResponseDto getLikes(
            @PathVariable @Positive Long id,
            Authentication authentication
    ) {
        return reviewLikeService.getLikes(
                id,
                getOptionalCurrentUserId(authentication)
        );
    }

    private Long getOptionalCurrentUserId(
            Authentication authentication
    ) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }

        return getCurrentUserId(authentication);
    }

    @PostMapping("/{id}/report")
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponseDto createReport(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ReportRequestDto request,
            Authentication authentication
    ) {
        return reportService.createReport(
                id,
                getCurrentUserId(authentication),
                request
        );
    }
}
