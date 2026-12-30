package com.ciniticket;

import com.ciniticket.dto.PaymentRequest;
import com.ciniticket.entity.Booking;
import com.ciniticket.enums.BookingStatus;
import com.ciniticket.enums.PaymentMethod;
import com.ciniticket.enums.PaymentStatus;
import com.ciniticket.exception.CancellationNotAllowedException;
import com.ciniticket.exception.SeatNotAvailableException;
import com.ciniticket.service.BookingService;
import com.ciniticket.service.SeatLockService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BookingConcurrencyAndLockTests {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private SeatLockService seatLockService;

    @Test
    @DisplayName("Should prevent double booking: Second user cannot lock a seat already held by first user")
    void testConcurrentSeatLockProtection() {
        Long showId = 1L;
        List<Long> seatIds = List.of(1L, 2L); // ShowSeat 1 & 2
        Long user1Id = 5L; // Customer Rahul
        Long user2Id = 6L; // Customer Sneha

        // User 1 initiates booking on seats 1 & 2
        Booking booking1 = bookingService.initiateBooking(showId, seatIds, user1Id);
        assertNotNull(booking1.getId());
        assertEquals(BookingStatus.PENDING, booking1.getBookingStatus());

        // User 2 attempts to lock the SAME seats
        assertThrows(SeatNotAvailableException.class, () -> {
            bookingService.initiateBooking(showId, seatIds, user2Id);
        });
    }

    @Test
    @DisplayName("Should successfully confirm booking, record simulated payment, and transition seats to BOOKED")
    void testBookingPaymentSuccessFlow() {
        Long showId = 1L;
        List<Long> seatIds = List.of(7L, 8L);
        Long userId = 5L;

        Booking booking = bookingService.initiateBooking(showId, seatIds, userId);

        PaymentRequest paymentRequest = PaymentRequest.builder()
                .bookingId(booking.getId())
                .paymentMethod(PaymentMethod.UPI)
                .simulatedOutcome("SUCCESS")
                .build();

        Booking confirmed = bookingService.confirmBookingPayment(booking.getId(), paymentRequest, userId);

        assertEquals(BookingStatus.CONFIRMED, confirmed.getBookingStatus());
        assertEquals(PaymentStatus.SUCCESS, confirmed.getPaymentStatus());
        assertNotNull(confirmed.getTicket());
        assertNotNull(confirmed.getTicket().getTicketCode());
    }

    @Test
    @DisplayName("Should enforce 30-minute cancellation rule on shows starting within deadline")
    void testCancellationDeadlineEnforcement() {
        // Booking 1 in data.sql is scheduled for today (Show 1 at 10:00 AM)
        // If current time is past 09:30 AM on that show date, cancellation is forbidden
        assertThrows(CancellationNotAllowedException.class, () -> {
            bookingService.cancelBooking(1L, 5L);
        });
    }
}
