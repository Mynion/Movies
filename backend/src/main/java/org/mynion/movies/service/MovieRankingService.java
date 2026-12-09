
package org.mynion.movies.service;

import org.mynion.movies.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieRankingService {

    private final RatingRepository ratingRepository;

    public MovieRankingService(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    public List<MovieRankingDto> getTopRatedMovies() {
        return ratingRepository.findMovieRanking()
                .stream()
                .map(row -> new MovieRankingDto(
                        (String) row[0],
                        ((Number) row[1]).doubleValue(),
                        ((Number) row[2]).longValue()
                ))
                .toList();
    }
}
