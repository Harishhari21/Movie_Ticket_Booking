package com.ciniticket.service.impl;

import com.ciniticket.dto.MovieDto;
import com.ciniticket.entity.Genre;
import com.ciniticket.entity.Language;
import com.ciniticket.entity.Movie;
import com.ciniticket.enums.MovieStatus;
import com.ciniticket.exception.MovieNotFoundException;
import com.ciniticket.repository.GenreRepository;
import com.ciniticket.repository.LanguageRepository;
import com.ciniticket.repository.MovieRepository;
import com.ciniticket.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class MovieServiceImpl implements MovieService {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private LanguageRepository languageRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Override
    public Movie createMovie(MovieDto dto) {
        Language language = languageRepository.findById(dto.getLanguageId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid language ID: " + dto.getLanguageId()));

        Set<Genre> genres = new HashSet<>(genreRepository.findAllById(dto.getGenreIds()));

        Movie movie = Movie.builder()
                .title(dto.getTitle().trim())
                .description(dto.getDescription())
                .durationMinutes(dto.getDurationMinutes())
                .releaseDate(dto.getReleaseDate())
                .language(language)
                .certificate(dto.getCertificate().trim())
                .posterUrl(dto.getPosterUrl())
                .trailerUrl(dto.getTrailerUrl())
                .director(dto.getDirector())
                .castMembers(dto.getCastMembers())
                .status(dto.getStatus())
                .genres(genres)
                .build();

        return movieRepository.save(movie);
    }

    @Override
    public Movie updateMovie(Long movieId, MovieDto dto) {
        Movie movie = getMovieById(movieId);
        Language language = languageRepository.findById(dto.getLanguageId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid language ID: " + dto.getLanguageId()));

        Set<Genre> genres = new HashSet<>(genreRepository.findAllById(dto.getGenreIds()));

        movie.setTitle(dto.getTitle().trim());
        movie.setDescription(dto.getDescription());
        movie.setDurationMinutes(dto.getDurationMinutes());
        movie.setReleaseDate(dto.getReleaseDate());
        movie.setLanguage(language);
        movie.setCertificate(dto.getCertificate().trim());
        movie.setPosterUrl(dto.getPosterUrl());
        movie.setTrailerUrl(dto.getTrailerUrl());
        movie.setDirector(dto.getDirector());
        movie.setCastMembers(dto.getCastMembers());
        movie.setStatus(dto.getStatus());
        movie.setGenres(genres);

        return movieRepository.save(movie);
    }

    @Override
    @Transactional(readOnly = true)
    public Movie getMovieById(Long movieId) {
        return movieRepository.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + movieId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> getAllMovies() {
        return movieRepository.findAllByOrderByIdDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> getMoviesByStatus(MovieStatus status) {
        return movieRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> filterMovies(MovieStatus status, Long languageId, Long genreId, String keyword) {
        return filterMovies(status, null, languageId, genreId, keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> filterMovies(MovieStatus status, Long cityId, Long languageId, Long genreId, String keyword) {
        return filterMovies(status, cityId, languageId, genreId, keyword, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> filterMovies(MovieStatus status, Long cityId, Long languageId, Long genreId, String keyword, LocalDate showDate) {
        String kw = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        LocalDateTime now = LocalDateTime.now();
        // For today, only remaining shows count; other dates use the full day
        LocalDateTime dayStart = (showDate == null) ? now
                : (showDate.equals(LocalDate.now()) ? now : showDate.atStartOfDay());
        LocalDateTime dayEnd = (showDate == null) ? now.plusDays(1) : showDate.plusDays(1).atStartOfDay();
        List<Movie> movies = movieRepository.filterMovies(status, cityId, languageId, genreId, kw,
                now, LocalDate.now(), showDate != null, dayStart, dayEnd);
        movies.sort(Comparator
                .comparingInt((Movie m) -> m.getStatus() == MovieStatus.NOW_SHOWING ? 0 : 1)
                .thenComparing(Movie::getId, Comparator.reverseOrder()));
        return movies;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> getMoviesShowingInCity(Long cityId) {
        return movieRepository.findMoviesCurrentlyShowingInCity(cityId, LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> getUpcomingMovies() {
        return movieRepository.findUpcomingMovies(LocalDate.now());
    }

    @Override
    @Scheduled(fixedDelay = 60000)
    public int promoteReleasedUpcomingMovies() {
        return movieRepository.promoteReleasedMoviesToNowShowing(LocalDate.now());
    }

    @Override
    public void deleteMovie(Long movieId) {
        Movie movie = getMovieById(movieId);
        movie.setStatus(MovieStatus.INACTIVE);
        movieRepository.save(movie);
    }
}
