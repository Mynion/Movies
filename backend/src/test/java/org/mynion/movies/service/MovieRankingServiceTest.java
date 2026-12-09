
package org.mynion.movies.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mynion.movies.repository.RatingRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieRankingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieRankingService movieRankingService;

    @Test
    void shouldReturnMoviesOrderedByAverageRating() {
        // given
        List<Object[]> rankingData = List.of(
                new Object[]{"Interstellar", 9.0, 2L},
                new Object[]{"Incepcja", 8.0, 2L}
        );

        when(ratingRepository.findMovieRanking())
                .thenReturn(rankingData);

        // when
        var result = movieRankingService.getTopRatedMovies();

        // then
        assertThat(result).hasSize(2);

        assertThat(result.get(0).getTitle()).isEqualTo("Interstellar");
        assertThat(result.get(0).getAverageRating()).isEqualTo(9.0);
        assertThat(result.get(0).getRatingsCount()).isEqualTo(2L);

        assertThat(result.get(1).getTitle()).isEqualTo("Incepcja");
        assertThat(result.get(1).getAverageRating()).isEqualTo(8.0);
        assertThat(result.get(1).getRatingsCount()).isEqualTo(2L);

        verify(ratingRepository).findMovieRanking();
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoRatedMovies() {
        // given
        when(ratingRepository.findMovieRanking())
                .thenReturn(List.of());

        // when
        var result = movieRankingService.getTopRatedMovies();

        // then
        assertThat(result).isEmpty();

        verify(ratingRepository).findMovieRanking();
    }
}
