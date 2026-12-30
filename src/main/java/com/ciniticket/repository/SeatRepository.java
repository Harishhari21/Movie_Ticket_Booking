package com.ciniticket.repository;

import com.ciniticket.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    @Query("SELECT s FROM Seat s WHERE s.screen.id = :screenId AND s.active = true ORDER BY LENGTH(s.rowLabel) ASC, s.rowLabel ASC, s.columnNumber ASC")
    List<Seat> findByScreenIdAndActiveTrueOrderByRowLabelAscColumnNumberAsc(@Param("screenId") Long screenId);

    @Query("SELECT s FROM Seat s WHERE s.screen.id = :screenId ORDER BY LENGTH(s.rowLabel) ASC, s.rowLabel ASC, s.columnNumber ASC")
    List<Seat> findByScreenIdOrderByRowLabelAscColumnNumberAsc(@Param("screenId") Long screenId);

    Optional<Seat> findByScreenIdAndSeatNumber(Long screenId, String seatNumber);
    long countByScreenIdAndCategoryId(Long screenId, Long categoryId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Seat s WHERE s.screen.id = :screenId")
    int deleteByScreenId(@Param("screenId") Long screenId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Seat s WHERE s.screen.theatre.id = :theatreId")
    int deleteByTheatreId(@Param("theatreId") Long theatreId);
}
