package com.ciniticket.service;

import com.ciniticket.dto.BookingResponseDto;
import com.ciniticket.dto.PaymentRequest;
import com.ciniticket.entity.Booking;

import java.util.List;

public interface BookingService {
    Booking initiateBooking(Long showId, List<Long> showSeatIds, Long userId);
    Booking confirmBookingPayment(Long bookingId, PaymentRequest paymentRequest, Long userId);
    Booking cancelBooking(Long bookingId, Long userId);
    Booking getBookingById(Long bookingId);
    BookingResponseDto getBookingResponseDto(Long bookingId);
    List<BookingResponseDto> getUserBookings(Long userId);
    List<BookingResponseDto> getVendorBookings(Long vendorId);
    List<BookingResponseDto> getAllBookings();
}
