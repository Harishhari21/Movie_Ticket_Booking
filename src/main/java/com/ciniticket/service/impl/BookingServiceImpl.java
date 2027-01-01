package com.ciniticket.service.impl;

import com.ciniticket.dto.BookingResponseDto;
import com.ciniticket.dto.BookingSummaryDto;
import com.ciniticket.dto.PaymentRequest;
import com.ciniticket.entity.*;
import com.ciniticket.enums.BookingStatus;
import com.ciniticket.enums.PaymentStatus;
import com.ciniticket.enums.SeatStatus;
import com.ciniticket.exception.BookingNotFoundException;
import com.ciniticket.exception.CancellationNotAllowedException;
import com.ciniticket.exception.PaymentFailedException;
import com.ciniticket.exception.UnauthorizedAccessException;
import com.ciniticket.repository.BookingRepository;
import com.ciniticket.repository.BookingSeatRepository;
import com.ciniticket.repository.ShowSeatRepository;
import com.ciniticket.repository.UserRepository;
import com.ciniticket.service.*;
import com.ciniticket.util.BookingNumberUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingSeatRepository bookingSeatRepository;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShowService showService;

    @Autowired
    private SeatLockService seatLockService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private TicketService ticketService;

    private static final int CANCELLATION_DEADLINE_MINUTES = 30;

    @Override
    public Booking initiateBooking(Long showId, List<Long> showSeatIds, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedAccessException("User session invalid. Please log in again."));

        Show show = showService.getShowById(showId);

        if (!show.isActive() || !LocalDateTime.now().isBefore(show.getStartTime())) {
            throw new IllegalStateException("This show has already started. Please choose another show time.");
        }

        // 1. Lock the selected seats (Handles concurrency + pessimistic row locks)
        List<ShowSeat> lockedSeats = seatLockService.lockSeats(showId, showSeatIds, userId);

        // 2. Compute total amount
        BigDecimal totalAmount = lockedSeats.stream()
                .map(ShowSeat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 3. Create Pending Booking
        String bookingNumber = BookingNumberUtil.generateBookingNumber();
        Booking booking = Booking.builder()
                .bookingNumber(bookingNumber)
                .user(user)
                .show(show)
                .totalSeats(lockedSeats.size())
                .totalAmount(totalAmount)
                .bookingStatus(BookingStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        // 4. Create Booking Seats
        List<BookingSeat> bookingSeats = new ArrayList<>();
        for (ShowSeat ss : lockedSeats) {
            BookingSeat bs = BookingSeat.builder()
                    .booking(savedBooking)
                    .showSeat(ss)
                    .seatNumber(ss.getSeat().getSeatNumber())
                    .categoryName(ss.getSeat().getCategory().getCategoryName())
                    .priceCharged(ss.getPrice())
                    .build();
            bookingSeats.add(bs);
        }
        bookingSeatRepository.saveAll(bookingSeats);
        savedBooking.setBookingSeats(bookingSeats);

        return savedBooking;
    }

    @Override
    public Booking confirmBookingPayment(Long bookingId, PaymentRequest paymentRequest, Long userId) {
        Booking booking = getBookingById(bookingId);

        if (!booking.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("Access denied: This booking belongs to another user.");
        }

        if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            return booking; // Already confirmed
        }

        List<Long> showSeatIds = booking.getBookingSeats().stream()
                .map(bs -> bs.getShowSeat().getId())
                .collect(Collectors.toList());

        List<ShowSeat> showSeats = showSeatRepository.findAllByIdWithPessimisticLock(showSeatIds);

        try {
            // Process Simulated Payment
            Payment payment = paymentService.processPayment(booking, paymentRequest);

            // Payment succeeded: Mark seats as BOOKED
            for (ShowSeat ss : showSeats) {
                ss.setSeatStatus(SeatStatus.BOOKED);
                ss.setLockExpiryTime(null);
            }
            showSeatRepository.saveAll(showSeats);

            booking.setBookingStatus(BookingStatus.CONFIRMED);
            booking.setPaymentStatus(PaymentStatus.SUCCESS);
            booking.setPayment(payment);
            Booking confirmedBooking = bookingRepository.save(booking);

            // Generate Ticket & QR Code
            ticketService.generateTicket(confirmedBooking);

            return confirmedBooking;

        } catch (PaymentFailedException pfe) {
            // Payment failed: Release seat locks back to AVAILABLE
            for (ShowSeat ss : showSeats) {
                ss.setSeatStatus(SeatStatus.AVAILABLE);
                ss.setLockedByUser(null);
                ss.setLockExpiryTime(null);
            }
            showSeatRepository.saveAll(showSeats);

            booking.setBookingStatus(BookingStatus.FAILED);
            booking.setPaymentStatus(PaymentStatus.FAILED);
            bookingRepository.save(booking);

            throw pfe;
        }
    }

    @Override
    public Booking cancelBooking(Long bookingId, Long userId) {
        Booking booking = getBookingById(bookingId);

        if (!booking.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("Access denied: You cannot cancel another user's booking.");
        }

        if (booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new CancellationNotAllowedException("Only confirmed bookings can be cancelled.");
        }

        // Validate 30-minute cancellation rule
        LocalDateTime showStart = booking.getShow().getStartTime();
        LocalDateTime deadline = showStart.minusMinutes(CANCELLATION_DEADLINE_MINUTES);
        LocalDateTime now = LocalDateTime.now();

        if (now.isAfter(deadline)) {
            throw new CancellationNotAllowedException("Ticket cancellation is available only up to 30 minutes before the show.");
        }

        // 1. Release booked seats back to AVAILABLE
        List<Long> showSeatIds = booking.getBookingSeats().stream()
                .map(bs -> bs.getShowSeat().getId())
                .collect(Collectors.toList());

        List<ShowSeat> showSeats = showSeatRepository.findAllByIdWithPessimisticLock(showSeatIds);
        for (ShowSeat ss : showSeats) {
            ss.setSeatStatus(SeatStatus.AVAILABLE);
            ss.setLockedByUser(null);
            ss.setLockExpiryTime(null);
        }
        showSeatRepository.saveAll(showSeats);

        // 2. Process fake refund
        paymentService.refundPayment(booking);

        // 3. Mark booking as CANCELLED
        booking.setBookingStatus(BookingStatus.CANCELLED);
        booking.setPaymentStatus(PaymentStatus.REFUNDED);

        return bookingRepository.save(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public Booking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with id: " + bookingId));
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponseDto getBookingResponseDto(Long bookingId) {
        Booking booking = getBookingById(bookingId);
        return mapToResponseDto(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getUserBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByBookingDateDesc(userId).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getVendorBookings(Long vendorId) {
        return bookingRepository.findByShowTheatreVendorIdOrderByBookingDateDesc(vendorId).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getAllBookings() {
        return bookingRepository.findAllByOrderByBookingDateDesc().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

@Override
    @Transactional(readOnly = true)
    public BookingSummaryDto getAdminBookings(String keyword, Long movieId, Long theatreId, Long screenId, BookingStatus status,
                                              LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return getBookingsFiltered(null, keyword, movieId, theatreId, screenId, status, startDate, endDate, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingSummaryDto getVendorBookingsFiltered(Long vendorId, String keyword, Long movieId, Long theatreId, Long screenId,
                                                       BookingStatus status, LocalDate startDate, LocalDate endDate,
                                                       Pageable pageable) {
        return getBookingsFiltered(vendorId, keyword, movieId, theatreId, screenId, status, startDate, endDate, pageable);
    }

    private BookingSummaryDto getBookingsFiltered(Long vendorId, String keyword, Long movieId, Long theatreId, Long screenId,
                                                  BookingStatus status, LocalDate startDate, LocalDate endDate,
                                                  Pageable pageable) {
        String cleanKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() : null;
        // Exclusive upper bound so the whole end date is included.
        LocalDateTime endDateTime = endDate != null ? endDate.plusDays(1).atStartOfDay() : null;

        Page<BookingResponseDto> bookings = bookingRepository
                .searchBookings(vendorId, cleanKeyword, movieId, theatreId, screenId, status, startDateTime, endDateTime, pageable)
                .map(this::mapToResponseDto);

        List<Object[]> summaryRows = bookingRepository
                .summarizeBookings(vendorId, cleanKeyword, movieId, theatreId, screenId, status, startDateTime, endDateTime);
        long totalBookings = 0;
        long totalTickets = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (!summaryRows.isEmpty() && summaryRows.get(0) != null) {
            Object[] row = summaryRows.get(0);
            totalBookings = row[0] != null ? ((Number) row[0]).longValue() : 0;
            totalTickets = row[1] != null ? ((Number) row[1]).longValue() : 0;
            totalAmount = row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO;
        }
        BigDecimal confirmedAmount = bookingRepository
                .sumConfirmedAmount(vendorId, cleanKeyword, movieId, theatreId, screenId, status, startDateTime, endDateTime);

        return BookingSummaryDto.builder()
                .bookings(bookings)
                .totalBookings(totalBookings)
                .totalTickets(totalTickets)
                .totalAmount(totalAmount)
                .confirmedAmount(confirmedAmount != null ? confirmedAmount : BigDecimal.ZERO)
                .build();
    }

    private BookingResponseDto mapToResponseDto(Booking booking) {
        Show show = booking.getShow();
        List<String> seatNums = booking.getBookingSeats().stream()
                .map(BookingSeat::getSeatNumber)
                .collect(Collectors.toList());

        List<String> categories = booking.getBookingSeats().stream()
                .map(BookingSeat::getCategoryName)
                .distinct()
                .collect(Collectors.toList());

        boolean eligibleForCancel = booking.getBookingStatus() == BookingStatus.CONFIRMED &&
                LocalDateTime.now().isBefore(show.getStartTime().minusMinutes(CANCELLATION_DEADLINE_MINUTES));

        String qrBase64 = null;
        String ticketCode = null;
        if (booking.getTicket() != null) {
            ticketCode = booking.getTicket().getTicketCode();
            try {
                qrBase64 = ticketService.getTicketQrBase64(booking.getTicket());
            } catch (Exception ignored) {}
        }

        String txnId = (booking.getPayment() != null) ? booking.getPayment().getTransactionId() : null;

        return BookingResponseDto.builder()
                .bookingId(booking.getId())
                .bookingNumber(booking.getBookingNumber())
                .userName(booking.getUser() != null ? booking.getUser().getFullName() : null)
                .userEmail(booking.getUser() != null ? booking.getUser().getEmail() : null)
                .userPhone(booking.getUser() != null ? booking.getUser().getPhoneNumber() : null)
                .movieTitle(show.getMovie().getTitle())
                .posterUrl(show.getMovie().getPosterUrl())
                .theatreName(show.getTheatre().getTheatreName())
                .screenName(show.getScreen().getScreenName())
                .cityName(show.getTheatre().getCity().getCityName())
                .showDate(show.getShowDate())
                .showStartTime(show.getStartTime())
                .showEndTime(show.getEndTime())
                .seatNumbers(seatNums)
                .seatCategories(categories)
                .totalSeats(booking.getTotalSeats())
                .totalAmount(booking.getTotalAmount())
                .bookingStatus(booking.getBookingStatus())
                .paymentStatus(booking.getPaymentStatus())
                .transactionId(txnId)
                .ticketCode(ticketCode)
                .qrBase64(qrBase64)
                .eligibleForCancellation(eligibleForCancel)
                .showActive(show.isActive())
                .bookingTime(booking.getBookingDate())
                .build();
    }
}
