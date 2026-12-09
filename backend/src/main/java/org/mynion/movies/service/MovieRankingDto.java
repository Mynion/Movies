package org.mynion.movies.service;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MovieRankingDto {

    private String title;
    private double averageRating;
    private long ratingsCount;
}
