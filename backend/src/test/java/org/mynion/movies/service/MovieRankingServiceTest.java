package org.mynion.movies.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mynion.movies.repository.ReviewRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieRankingServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private MovieRankingService movieRankingService;

    @Test
    void shouldReturnMoviesOrderedByAverageRating() {
        // given
        List<Object[]> rankingData = List.of(
                new Object[]{"Incepcja", 8.5, 10L},
                new Object[]{"Interstellar", 9.2, 15L},
                new Object[]{"Titanic", 7.8, 5L}
        );

        when(reviewRepository.findMovieRanking())
                .thenReturn(rankingData);

        // when
        var result = movieRankingService.getTopRatedMovies();

        // then
        assertThat(result).hasSize(3);

        assertThat(result.get(0).getTitle()).isEqualTo("Interstellar");
        assertThat(result.get(0).getAverageRating()).isEqualTo(9.2);

        assertThat(result.get(1).getTitle()).isEqualTo("Incepcja");
        assertThat(result.get(1).getAverageRating()).isEqualTo(8.5);

        assertThat(result.get(2).getTitle()).isEqualTo("Titanic");
        assertThat(result.get(2).getAverageRating()).isEqualTo(7.8);

        verify(reviewRepository).findMovieRanking();
    }
}
