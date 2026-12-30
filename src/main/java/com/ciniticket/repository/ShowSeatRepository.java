package com.ciniticket.repository;

import com.ciniticket.entity.ShowSeat;
import com.ciniticket.enums.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    @Query("SELECT ss FROM ShowSeat ss JOIN FETCH ss.seat s WHERE ss.show.id = :showId ORDER BY LENGTH(s.rowLabel) ASC, s.rowLabel ASC, s.columnNumber ASC")
    List<ShowSeat> findByShowIdOrderBySeatRowLabelAscSeatColumnNumberAsc(@Param("showId") Long showId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.id IN :ids")
    List<ShowSeat> findAllByIdWithPessimisticLock(@Param("ids") List<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.show.id = :showId AND ss.id IN :ids")
    List<ShowSeat> findByShowIdAndIdsWithLock(@Param("showId") Long showId, @Param("ids") List<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.show.id = :showId AND ss.seat.rowLabel IN :rowLabels")
    List<ShowSeat> findByShowIdAndRowLabelsWithLock(@Param("showId") Long showId, @Param("rowLabels") List<String> rowLabels);

    @Modifying
    @Query("UPDATE ShowSeat ss SET ss.seatStatus = com.ciniticket.enums.SeatStatus.AVAILABLE, " +
           "ss.lockedByUser = null, ss.lockExpiryTime = null " +
           "WHERE ss.seatStatus = com.ciniticket.enums.SeatStatus.LOCKED AND ss.lockExpiryTime < :now")
    int releaseExpiredLocks(@Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE ShowSeat ss SET ss.seatStatus = com.ciniticket.enums.SeatStatus.AVAILABLE, " +
           "ss.lockedByUser = null, ss.lockExpiryTime = null " +
           "WHERE ss.show.id = :showId")
    int resetSeatsForShow(@Param("showId") Long showId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ShowSeat ss SET ss.price = (SELECT c.defaultPrice FROM Seat s JOIN s.category c WHERE s.id = ss.seat.id) " +
           "WHERE ss.show.id IN (SELECT sh.id FROM Show sh WHERE sh.screen.id = :screenId AND sh.active = true AND sh.startTime >= :now) " +
           "AND ss.seatStatus IN (com.ciniticket.enums.SeatStatus.AVAILABLE, com.ciniticket.enums.SeatStatus.BLOCKED)")
    int syncUpcomingShowSeatPricesByScreen(@Param("screenId") Long screenId, @Param("now") LocalDateTime now);

    long countByShowIdAndSeatStatus(Long showId, SeatStatus status);

    @Query("SELECT ss.show.id, ss.seatStatus, COUNT(ss) FROM ShowSeat ss WHERE ss.show.id IN :showIds GROUP BY ss.show.id, ss.seatStatus")
    List<Object[]> countSeatStatusesByShowIds(@Param("showIds") List<Long> showIds);
}
