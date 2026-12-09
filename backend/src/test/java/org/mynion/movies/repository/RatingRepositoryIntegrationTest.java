
package org.mynion.movies.repository;

import org.junit.jupiter.api.Test;
import org.mynion.movies.entity.MediaItem;
import org.mynion.movies.entity.Rating;
import org.mynion.movies.entity.User;
import org.mynion.movies.enums.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;


import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RatingRepositoryIntegrationTest {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private MediaItemRepository mediaItemRepository;

    @Test
    void shouldReturnMoviesOrderedByAverageRating() {

        // given
        ratingRepository.deleteAll();
        ratingRepository.flush();

        User user1 = createUser("user1");
        User user2 = createUser("user2");
        User user3 = createUser("user3");


        MediaItem inception = createMovie("Incepcja", 27205L);
        MediaItem interstellar = createMovie("Interstellar", 157336L);

        // Incepcja: średnia 8.0
        createRating(user1, inception, "9.0");
        createRating(user2, inception, "7.0");

// Interstellar: średnia 9.0
        createRating(user1, interstellar, "9.0");
        createRating(user3, interstellar, "9.0");
        // when
        var result = ratingRepository.findMovieRanking();

// diagnostyka
        System.out.println("\n===== MOVIE RANKING =====");

        for (Object[] row : result) {
            System.out.println(
                    "Film: " + row[0]
                            + " | Średnia: " + row[1]
                            + " | Liczba ocen: " + row[2]
            );
        }

        System.out.println("=========================\n");

// then
        assertThat(result).hasSize(2);

        assertThat(result.get(0)[0]).isEqualTo("Interstellar");
        assertThat(((Number) result.get(0)[1]).doubleValue())
                .isEqualTo(9.0);

        assertThat(result.get(0)[2]).isEqualTo(2L);

        assertThat(result.get(1)[0]).isEqualTo("Incepcja");
        assertThat(((Number) result.get(1)[1]).doubleValue())
                .isEqualTo(8.0);

        assertThat(result.get(1)[2]).isEqualTo(2L);
    }

    private User createUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPasswordHash("password");
        user.setCreatedAt(Instant.now());

        return userRepo.saveAndFlush(user);
    }

    private MediaItem createMovie(String title, Long tmdbId) {
        return createMediaItem(title, MediaType.MOVIE, tmdbId);
    }

    private MediaItem createMediaItem(
            String title,
            MediaType mediaType,
            Long tmdbId
    ) {
        MediaItem item = new MediaItem();
        item.setTitle(title);
        item.setMediaType(mediaType);
        item.setTmdbId(tmdbId);

        return mediaItemRepository.saveAndFlush(item);
    }

    private void createRating(
            User user,
            MediaItem mediaItem,
            String value
    ) {
        Rating rating = new Rating();
        rating.setUser(user);
        rating.setMediaItem(mediaItem);
        rating.setValue(new BigDecimal(value));

        ratingRepository.saveAndFlush(rating);
    }
}
