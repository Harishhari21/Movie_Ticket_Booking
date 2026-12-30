package com.ciniticket.repository;

import com.ciniticket.entity.Booking;
import com.ciniticket.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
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
}
