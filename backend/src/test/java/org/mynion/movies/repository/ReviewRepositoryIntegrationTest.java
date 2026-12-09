package org.mynion.movies.repository;

import org.junit.jupiter.api.Test;
import org.mynion.movies.entity.MediaItem;
import org.mynion.movies.entity.Review;
import org.mynion.movies.entity.User;
import org.mynion.movies.enums.MediaType;
import org.mynion.movies.enums.Visibility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import java.time.Instant;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class ReviewRepositoryIntegrationTest {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private MediaItemRepository mediaItemRepository;

    @Test
    void shouldSaveAndFindReview() {
        // given
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPasswordHash("test-password");
        user.setCreatedAt(Instant.now());

        User savedUser = userRepo.saveAndFlush(user);

        MediaItem mediaItem = new MediaItem();
        mediaItem.setTitle("Incepcja");
        mediaItem.setDescription("Film science fiction.");
        mediaItem.setMediaType(MediaType.MOVIE);
        mediaItem.setTmdbId(27205L);

        MediaItem savedMediaItem =
                mediaItemRepository.saveAndFlush(mediaItem);

        Review review = new Review();
        review.setUser(savedUser);
        review.setMediaItem(savedMediaItem);
        review.setTitle("Świetny film");
        review.setContent("Bardzo dobra historia.");
        review.setVisibility(Visibility.PUBLIC);

        // when
        Review savedReview = reviewRepository.saveAndFlush(review);

        Optional<Review> result =
                reviewRepository.findById(savedReview.getId());

        // then
        assertThat(result).isPresent();
        assertThat(result.get().getTitle())
                .isEqualTo("Świetny film");
        assertThat(result.get().getContent())
                .isEqualTo("Bardzo dobra historia.");
        assertThat(result.get().getVisibility())
                .isEqualTo(Visibility.PUBLIC);
        assertThat(result.get().getUser().getId())
                .isEqualTo(savedUser.getId());
        assertThat(result.get().getMediaItem().getId())
                .isEqualTo(savedMediaItem.getId());
    }
}
