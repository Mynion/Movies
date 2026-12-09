
package org.mynion.movies.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import org.mynion.movies.repository.CommentRepository;
import org.mynion.movies.repository.ReviewLikeRepository;
import org.mynion.movies.repository.ReviewRepository;
import org.mynion.movies.repository.UserRepo;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserRepo userRepo;

    @Mock
    private MediaItemService mediaItemService;

    @Mock
    private ReviewMapper reviewMapper;

    @Mock
    private ReviewLikeRepository reviewLikeRepository;

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private ReviewService reviewService;

    private User user;
    private MediaItem mediaItem;
    private Review review;
    private ReviewResponseDto response;

    private static final Long USER_ID = 1L;
    private static final Long REVIEW_ID = 10L;
    private static final Long MEDIA_ITEM_ID = 20L;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(USER_ID);
        user.setUsername("testUser");

        mediaItem = new MediaItem();
        mediaItem.setId(MEDIA_ITEM_ID);

        review = new Review();
        review.setId(REVIEW_ID);
        review.setUser(user);
        review.setMediaItem(mediaItem);
        review.setTitle("Good movie");
        review.setContent("Great film!");
        review.setVisibility(Visibility.PUBLIC);

        response = mock(ReviewResponseDto.class);
    }

    @Test
    void shouldCreateReview() {
        CreateReviewRequestDto request = new CreateReviewRequestDto(
                550L,
                MediaType.MOVIE,
                null,
                null,
                "Good movie",
                "Great film!",
                Visibility.PUBLIC
        );

        when(userRepo.findById(USER_ID)).thenReturn(Optional.of(user));
        when(mediaItemService.findOrCreate(
                MediaType.MOVIE, 550L, null, null
        )).thenReturn(mediaItem);

        when(reviewRepository.existsByUserIdAndMediaItemId(
                USER_ID, MEDIA_ITEM_ID
        )).thenReturn(false);

        when(reviewRepository.saveAndFlush(any(Review.class)))
                .thenReturn(review);

        when(reviewLikeRepository.countByReviewId(REVIEW_ID))
                .thenReturn(2L);
        when(reviewLikeRepository.existsByReviewIdAndUserId(
                REVIEW_ID, USER_ID
        )).thenReturn(true);
        when(commentRepository.countByReviewId(REVIEW_ID))
                .thenReturn(3L);

        when(reviewMapper.toDto(review, 2L, true, 3L))
                .thenReturn(response);

        ReviewResponseDto result =
                reviewService.createReview(request, USER_ID);

        assertNotNull(result);
        assertSame(response, result);

        verify(reviewRepository).saveAndFlush(any(Review.class));
        verify(reviewMapper).toDto(review, 2L, true, 3L);
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        CreateReviewRequestDto request = new CreateReviewRequestDto(
                550L,
                MediaType.MOVIE,
                null,
                null,
                "Title",
                "Content",
                Visibility.PUBLIC
        );

        when(userRepo.findById(USER_ID)).thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> reviewService.createReview(request, USER_ID)
        );

        verifyNoInteractions(mediaItemService);
        verify(reviewRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldThrowExceptionWhenReviewAlreadyExists() {
        CreateReviewRequestDto request = new CreateReviewRequestDto(
                550L,
                MediaType.MOVIE,
                null,
                null,
                "Title",
                "Content",
                Visibility.PUBLIC
        );

        when(userRepo.findById(USER_ID)).thenReturn(Optional.of(user));
        when(mediaItemService.findOrCreate(
                MediaType.MOVIE, 550L, null, null
        )).thenReturn(mediaItem);

        when(reviewRepository.existsByUserIdAndMediaItemId(
                USER_ID, MEDIA_ITEM_ID
        )).thenReturn(true);

        assertThrows(
                ReviewAlreadyExistsException.class,
                () -> reviewService.createReview(request, USER_ID)
        );

        verify(reviewRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldReturnPublicReview() {
        when(reviewRepository.findById(REVIEW_ID))
                .thenReturn(Optional.of(review));

        when(reviewLikeRepository.countByReviewId(REVIEW_ID))
                .thenReturn(5L);
        when(reviewLikeRepository.existsByReviewIdAndUserId(
                REVIEW_ID, USER_ID
        )).thenReturn(true);
        when(commentRepository.countByReviewId(REVIEW_ID))
                .thenReturn(2L);

        when(reviewMapper.toDto(review, 5L, true, 2L))
                .thenReturn(response);

        ReviewResponseDto result =
                reviewService.getReview(REVIEW_ID, USER_ID);

        assertSame(response, result);
        verify(reviewMapper).toDto(review, 5L, true, 2L);
    }

    @Test
    void shouldReturnPrivateReviewToItsOwner() {
        review.setVisibility(Visibility.PRIVATE);

        when(reviewRepository.findById(REVIEW_ID))
                .thenReturn(Optional.of(review));
        when(reviewMapper.toDto(review, 0L, false, 0L))
                .thenReturn(response);

        ReviewResponseDto result =
                reviewService.getReview(REVIEW_ID, USER_ID);

        assertSame(response, result);

        verify(reviewMapper).toDto(review, 0L, false, 0L);
        verifyNoInteractions(reviewLikeRepository, commentRepository);
    }

    @Test
    void shouldNotReturnPrivateReviewToAnotherUser() {
        review.setVisibility(Visibility.PRIVATE);

        when(reviewRepository.findById(REVIEW_ID))
                .thenReturn(Optional.of(review));

        assertThrows(
                ReviewNotFoundException.class,
                () -> reviewService.getReview(REVIEW_ID, 2L)
        );

        verifyNoInteractions(reviewMapper);
    }

    @Test
    void shouldThrowExceptionWhenReviewDoesNotExist() {
        when(reviewRepository.findById(REVIEW_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                ReviewNotFoundException.class,
                () -> reviewService.getReview(REVIEW_ID, USER_ID)
        );
    }

    @Test
    void shouldUpdateOwnReview() {
        UpdateReviewRequestDto request = new UpdateReviewRequestDto(
                "Updated title",
                "Updated content",
                Visibility.PRIVATE
        );

        when(reviewRepository.findById(REVIEW_ID))
                .thenReturn(Optional.of(review));
        when(reviewMapper.toDto(review, 0L, false, 0L))
                .thenReturn(response);

        ReviewResponseDto result =
                reviewService.updateReview(REVIEW_ID, request, USER_ID);

        assertSame(response, result);
        assertEquals("Updated title", review.getTitle());
        assertEquals("Updated content", review.getContent());
        assertEquals(Visibility.PRIVATE, review.getVisibility());

        verify(reviewRepository).flush();
    }

    @Test
    void shouldNotUpdateAnotherUsersReview() {
        UpdateReviewRequestDto request = new UpdateReviewRequestDto(
                "Updated title",
                "Updated content",
                Visibility.PUBLIC
        );

        when(reviewRepository.findById(REVIEW_ID))
                .thenReturn(Optional.of(review));

        assertThrows(
                ReviewAccessDeniedException.class,
                () -> reviewService.updateReview(REVIEW_ID, request, 2L)
        );

        verify(reviewRepository, never()).flush();
    }

    @Test
    void shouldDeleteOwnReview() {
        when(reviewRepository.findById(REVIEW_ID))
                .thenReturn(Optional.of(review));

        assertDoesNotThrow(
                () -> reviewService.deleteReview(REVIEW_ID, USER_ID)
        );

        verify(reviewRepository).delete(review);
    }

    @Test
    void shouldNotDeleteAnotherUsersReview() {
        when(reviewRepository.findById(REVIEW_ID))
                .thenReturn(Optional.of(review));

        assertThrows(
                ReviewAccessDeniedException.class,
                () -> reviewService.deleteReview(REVIEW_ID, 2L)
        );

        verify(reviewRepository, never()).delete(any(Review.class));
    }

    @Test
    void shouldReturnUserReviews() {
        when(reviewRepository.findByUserId(USER_ID))
                .thenReturn(List.of(review));

        when(reviewLikeRepository.countByReviewId(REVIEW_ID))
                .thenReturn(1L);
        when(reviewLikeRepository.existsByReviewIdAndUserId(
                REVIEW_ID, USER_ID
        )).thenReturn(false);
        when(commentRepository.countByReviewId(REVIEW_ID))
                .thenReturn(4L);

        when(reviewMapper.toDto(review, 1L, false, 4L))
                .thenReturn(response);

        List<ReviewResponseDto> result =
                reviewService.getUserReviews(USER_ID);

        assertEquals(1, result.size());
        assertSame(response, result.get(0));
    }
}
