package org.mynion.movies.controller;

import jakarta.validation.constraints.Positive;
import org.mynion.movies.dto.review.ReviewResponseDto;
import org.mynion.movies.exception.UserNotFoundException;
import org.mynion.movies.repository.UserRepo;
import org.mynion.movies.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/reviews")
@Validated
public class AdminReviewController {

    private final ReviewService reviewService;
    private final UserRepo userRepo;

    public AdminReviewController(
            ReviewService reviewService,
            UserRepo userRepo
    ) {
        this.reviewService = reviewService;
        this.userRepo = userRepo;
    }

    @GetMapping
    public List<ReviewResponseDto> getReviews(
            @RequestParam(required = false) String query,
            Authentication authentication
    ) {
        Long adminId = userRepo
                .findByUsername(authentication.getName())
                .orElseThrow(UserNotFoundException::new)
                .getId();

        return reviewService.getAdminReviews(query, adminId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(
            @PathVariable @Positive Long id
    ) {
        reviewService.deleteReviewAsAdmin(id);
    }
}