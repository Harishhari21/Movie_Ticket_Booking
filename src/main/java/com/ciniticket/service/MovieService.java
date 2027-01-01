package com.ciniticket.service;

import com.ciniticket.dto.MovieDto;
import com.ciniticket.entity.Movie;
import com.ciniticket.enums.MovieStatus;

import java.time.LocalDate;
import java.util.List;

public interface MovieService {
    Movie createMovie(MovieDto movieDto);
    Movie updateMovie(Long movieId, MovieDto movieDto);
    Movie getMovieById(Long movieId);
    List<Movie> getAllMovies();
    List<Movie> getMoviesByStatus(MovieStatus status);
    List<Movie> filterMovies(MovieStatus status, Long languageId, Long genreId, String keyword);
    List<Movie> filterMovies(MovieStatus status, Long cityId, Long languageId, Long genreId, String keyword);
    List<Movie> filterMovies(MovieStatus status, Long cityId, Long languageId, Long genreId, String keyword, LocalDate showDate);
    List<Movie> getMoviesShowingInCity(Long cityId);
    List<Movie> getUpcomingMovies();
    int promoteReleasedUpcomingMovies();
    void deleteMovie(Long movieId);
}
