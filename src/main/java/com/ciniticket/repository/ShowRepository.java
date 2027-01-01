package com.ciniticket.repository;

import com.ciniticket.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByScreenTheatreVendorId(Long vendorId);
    long countByScreenId(Long screenId);
    long countByTheatreId(Long theatreId);
    List<Show> findByScreenTheatreVendorIdOrderByIdDesc(Long vendorId);
    List<Show> findAllByOrderByShowDateDescStartTimeDesc();
    List<Show> findByMovieIdAndTheatreCityIdAndShowDateAndActiveTrue(Long movieId, Long cityId, LocalDate showDate);
    List<Show> findByMovieIdAndShowDateAndActiveTrue(Long movieId, LocalDate showDate);
    List<Show> findByTheatreIdAndShowDateAndActiveTrueOrderByStartTimeAsc(Long theatreId, LocalDate showDate);

    @Query("SELECT DISTINCT s.showDate FROM Show s WHERE s.theatre.id = :theatreId AND " +
           "s.active = true AND s.theatre.active = true AND s.startTime >= :now " +
           "ORDER BY s.showDate ASC")
    List<LocalDate> findAvailableDatesForTheatre(@Param("theatreId") Long theatreId,
                                                 @Param("now") LocalDateTime now);

    @Query("SELECT s FROM Show s WHERE s.screen.id = :screenId AND s.showDate = :showDate AND s.active = true AND " +
           "((s.startTime < :endTime AND s.endTime > :startTime) OR (s.startTime = :startTime))")
    List<Show> findConflictingShows(@Param("screenId") Long screenId,
                                    @Param("showDate") LocalDate showDate,
                                    @Param("startTime") LocalDateTime startTime,
                                    @Param("endTime") LocalDateTime endTime);

    @Query("SELECT s FROM Show s WHERE s.theatre.vendor.id = :vendorId AND s.showDate = CURRENT_DATE")
    List<Show> findTodaysShowsByVendor(@Param("vendorId") Long vendorId);

    @Query("SELECT COUNT(s) FROM Show s WHERE s.showDate = CURRENT_DATE")
    long countTodaysShows();

    @Query("SELECT DISTINCT s.showDate FROM Show s WHERE s.movie.id = :movieId AND " +
           "s.active = true AND s.theatre.active = true AND s.startTime >= :now AND " +
           "(:cityId IS NULL OR s.theatre.city.id = :cityId) " +
           "ORDER BY s.showDate ASC")
    List<LocalDate> findAvailableDatesForMovieInCity(@Param("movieId") Long movieId,
                                                     @Param("cityId") Long cityId,
                                                     @Param("now") LocalDateTime now);

    @Query("SELECT DISTINCT s.movie.id FROM Show s WHERE " +
           "s.active = true AND s.theatre.active = true AND " +
           "s.movie.status = com.ciniticket.enums.MovieStatus.UPCOMING AND " +
           "s.startTime >= :now AND " +
           "(:cityId IS NULL OR s.theatre.city.id = :cityId)")
    List<Long> findUpcomingMovieIdsWithAdvanceShows(@Param("cityId") Long cityId,
                                                    @Param("now") LocalDateTime now);
}
