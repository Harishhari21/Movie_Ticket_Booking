package com.ciniticket.repository;

import com.ciniticket.entity.Movie;
import com.ciniticket.enums.MovieStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findAllByOrderByIdDesc();
    List<Movie> findByStatus(MovieStatus status);

    @Query("SELECT DISTINCT m FROM Movie m LEFT JOIN m.genres g WHERE " +
           "m.status <> com.ciniticket.enums.MovieStatus.INACTIVE AND " +
           "(:status IS NULL OR m.status = :status) AND " +
           "((:hasDate = false AND " +
           "  ((m.status = com.ciniticket.enums.MovieStatus.NOW_SHOWING AND " +
           "    EXISTS (SELECT s.id FROM Show s WHERE s.movie = m AND s.active = true AND s.theatre.active = true " +
           "            AND s.startTime >= :now AND (:cityId IS NULL OR s.theatre.city.id = :cityId))) " +
           "   OR " +
           "   (m.status = com.ciniticket.enums.MovieStatus.UPCOMING AND m.releaseDate >= :today))) " +
           " OR " +
           " (:hasDate = true AND " +
           "  EXISTS (SELECT sd.id FROM Show sd WHERE sd.movie = m AND sd.active = true AND sd.theatre.active = true " +
           "          AND sd.startTime >= :dayStart AND sd.startTime < :dayEnd " +
           "          AND (:cityId IS NULL OR sd.theatre.city.id = :cityId)))) AND " +
           "(:languageId IS NULL OR m.language.id = :languageId) AND " +
           "(:genreId IS NULL OR g.id = :genreId) AND " +
           "(CAST(:keyword AS string) IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) " +
           " OR EXISTS (SELECT s2.id FROM Show s2 WHERE s2.movie = m AND s2.active = true AND s2.theatre.active = true " +
           "            AND s2.startTime >= :now AND (:cityId IS NULL OR s2.theatre.city.id = :cityId) " +
           "            AND LOWER(s2.theatre.theatreName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))))")
    List<Movie> filterMovies(@Param("status") MovieStatus status,
                             @Param("cityId") Long cityId,
                             @Param("languageId") Long languageId,
                             @Param("genreId") Long genreId,
                             @Param("keyword") String keyword,
                             @Param("now") LocalDateTime now,
                             @Param("today") LocalDate today,
                             @Param("hasDate") boolean hasDate,
                             @Param("dayStart") LocalDateTime dayStart,
                             @Param("dayEnd") LocalDateTime dayEnd);

    @Query("SELECT DISTINCT s.movie FROM Show s WHERE " +
           "s.active = true AND s.theatre.active = true AND " +
           "s.movie.status = com.ciniticket.enums.MovieStatus.NOW_SHOWING AND " +
           "s.startTime >= :now AND " +
           "(:cityId IS NULL OR s.theatre.city.id = :cityId)")
    List<Movie> findMoviesCurrentlyShowingInCity(@Param("cityId") Long cityId,
                                                 @Param("now") LocalDateTime now);

    @Query("SELECT m FROM Movie m WHERE m.status = com.ciniticket.enums.MovieStatus.UPCOMING " +
           "AND m.releaseDate >= :today ORDER BY m.releaseDate ASC")
    List<Movie> findUpcomingMovies(@Param("today") LocalDate today);

    @Query("SELECT m FROM Movie m WHERE " +
           "LOWER(m.title) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) AND " +
           "((m.status = com.ciniticket.enums.MovieStatus.NOW_SHOWING AND " +
           "  EXISTS (SELECT s.id FROM Show s WHERE s.movie = m AND s.active = true AND s.theatre.active = true " +
           "          AND s.startTime >= :now)) " +
           " OR " +
           " (m.status = com.ciniticket.enums.MovieStatus.UPCOMING AND m.releaseDate >= :today)) " +
           "ORDER BY m.title ASC")
    List<Movie> findTitleSuggestions(@Param("keyword") String keyword,
                                     @Param("now") LocalDateTime now,
                                     @Param("today") LocalDate today,
                                     Pageable pageable);

    @Modifying
    @Query("UPDATE Movie m SET m.status = com.ciniticket.enums.MovieStatus.NOW_SHOWING " +
           "WHERE m.status = com.ciniticket.enums.MovieStatus.UPCOMING AND m.releaseDate <= :today")
    int promoteReleasedMoviesToNowShowing(@Param("today") LocalDate today);
}
