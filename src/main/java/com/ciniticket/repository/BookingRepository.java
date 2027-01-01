package com.ciniticket.repository;

import com.ciniticket.entity.Booking;
import com.ciniticket.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingNumber(String bookingNumber);

    List<Booking> findByUserIdOrderByBookingDateDesc(Long userId);

    List<Booking> findByShowTheatreVendorIdOrderByBookingDateDesc(Long vendorId);

    List<Booking> findByShowIdOrderByBookingDateDesc(Long showId);

    List<Booking> findAllByOrderByBookingDateDesc();

    long countByBookingStatus(BookingStatus status);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.show.theatre.vendor.id = :vendorId AND CAST(b.bookingDate AS date) = CURRENT_DATE AND b.bookingStatus = 'CONFIRMED'")
    long countTodaysConfirmedBookingsByVendor(@Param("vendorId") Long vendorId);

    @Query("SELECT COALESCE(SUM(b.totalSeats), 0) FROM Booking b WHERE b.show.theatre.vendor.id = :vendorId AND b.bookingStatus = 'CONFIRMED'")
    long sumTicketsSoldByVendor(@Param("vendorId") Long vendorId);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.show.theatre.vendor.id = :vendorId AND b.bookingStatus = 'CONFIRMED'")
    BigDecimal sumRevenueByVendor(@Param("vendorId") Long vendorId);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.bookingStatus = 'CONFIRMED'")
    BigDecimal sumTotalSystemRevenue();

    @Query("SELECT COALESCE(SUM(b.totalSeats), 0) FROM Booking b WHERE b.bookingStatus = 'CONFIRMED'")
    long sumTotalTicketsSold();

    @Query("""
SELECT b FROM Booking b WHERE (:vendorId IS NULL OR b.show.theatre.vendor.id = :vendorId)
              AND (CAST(:keyword AS string) IS NULL OR LOWER(b.user.fullName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                   OR LOWER(b.user.email) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')))
              AND (:movieId IS NULL OR b.show.movie.id = :movieId)
              AND (:theatreId IS NULL OR b.show.theatre.id = :theatreId)
              AND (:screenId IS NULL OR b.show.screen.id = :screenId)
              AND b.bookingStatus IN ('CONFIRMED', 'FAILED')
              AND (:status IS NULL OR b.bookingStatus = :status)
              AND (CAST(:startDateTime AS timestamp) IS NULL OR b.bookingDate >= :startDateTime)
              AND (CAST(:endDateTime AS timestamp) IS NULL OR b.bookingDate < :endDateTime) ORDER BY b.bookingDate DESC""")
    Page<Booking> searchBookings(@Param("vendorId") Long vendorId,
            @Param("keyword") String keyword,
            @Param("movieId") Long movieId,
            @Param("theatreId") Long theatreId,
            @Param("screenId") Long screenId,
            @Param("status") BookingStatus status,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
                                 Pageable pageable);

    @Query("""
SELECT COUNT(b), COALESCE(SUM(b.totalSeats), 0), COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE (:vendorId IS NULL OR b.show.theatre.vendor.id = :vendorId)
              AND (CAST(:keyword AS string) IS NULL OR LOWER(b.user.fullName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                   OR LOWER(b.user.email) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')))
              AND (:movieId IS NULL OR b.show.movie.id = :movieId)
              AND (:theatreId IS NULL OR b.show.theatre.id = :theatreId)
              AND (:screenId IS NULL OR b.show.screen.id = :screenId)
              AND b.bookingStatus IN ('CONFIRMED', 'FAILED')
              AND (:status IS NULL OR b.bookingStatus = :status)
              AND (CAST(:startDateTime AS timestamp) IS NULL OR b.bookingDate >= :startDateTime)
              AND (CAST(:endDateTime AS timestamp) IS NULL OR b.bookingDate < :endDateTime)""")
    List<Object[]> summarizeBookings(@Param("vendorId") Long vendorId,
            @Param("keyword") String keyword,
            @Param("movieId") Long movieId,
            @Param("theatreId") Long theatreId,
            @Param("screenId") Long screenId,
            @Param("status") BookingStatus status,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime);

    @Query("""
SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE (:vendorId IS NULL OR b.show.theatre.vendor.id = :vendorId)
              AND (CAST(:keyword AS string) IS NULL OR LOWER(b.user.fullName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
                   OR LOWER(b.user.email) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')))
              AND (:movieId IS NULL OR b.show.movie.id = :movieId)
              AND (:theatreId IS NULL OR b.show.theatre.id = :theatreId)
              AND (:screenId IS NULL OR b.show.screen.id = :screenId)
              AND b.bookingStatus IN ('CONFIRMED', 'FAILED')
              AND (:status IS NULL OR b.bookingStatus = :status)
              AND (CAST(:startDateTime AS timestamp) IS NULL OR b.bookingDate >= :startDateTime)
              AND (CAST(:endDateTime AS timestamp) IS NULL OR b.bookingDate < :endDateTime) AND b.bookingStatus = 'CONFIRMED'""")
    BigDecimal sumConfirmedAmount(@Param("vendorId") Long vendorId,
            @Param("keyword") String keyword,
            @Param("movieId") Long movieId,
            @Param("theatreId") Long theatreId,
            @Param("screenId") Long screenId,
            @Param("status") BookingStatus status,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime);
}
