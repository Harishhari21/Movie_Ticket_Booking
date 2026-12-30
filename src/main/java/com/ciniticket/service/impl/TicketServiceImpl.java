package com.ciniticket.service.impl;

import com.ciniticket.dto.TicketVerificationResponse;
import com.ciniticket.entity.Booking;
import com.ciniticket.entity.BookingSeat;
import com.ciniticket.entity.Ticket;
import com.ciniticket.entity.User;
import com.ciniticket.enums.BookingStatus;
import com.ciniticket.exception.BookingNotFoundException;
import com.ciniticket.repository.TicketRepository;
import com.ciniticket.service.TicketService;
import com.ciniticket.util.BookingNumberUtil;
import com.ciniticket.util.QrCodeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TicketServiceImpl implements TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Override
    public Ticket generateTicket(Booking booking) {
        String ticketCode = BookingNumberUtil.generateTicketCode();

        List<String> seatNumbers = booking.getBookingSeats().stream()
                .map(BookingSeat::getSeatNumber)
                .collect(Collectors.toList());

        String qrPayload = String.format(
                "CINI-TICKET|%s|%s|%s|%s|%s|%s",
                booking.getBookingNumber(),
                booking.getShow().getMovie().getTitle(),
                booking.getShow().getTheatre().getTheatreName(),
                booking.getShow().getScreen().getScreenName(),
                String.join(",", seatNumbers),
                ticketCode
        );

        Ticket ticket = Ticket.builder()
                .booking(booking)
                .ticketCode(ticketCode)
                .qrPayload(qrPayload)
                .verified(false)
                .build();

        return ticketRepository.save(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public Ticket getTicketByBookingId(Long bookingId) {
        return ticketRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Ticket not found for booking id: " + bookingId));
    }

    @Override
    @Transactional(readOnly = true)
    public Ticket getTicketByCode(String ticketCode) {
        return ticketRepository.findByTicketCode(ticketCode)
                .orElseThrow(() -> new BookingNotFoundException("Ticket not found with code: " + ticketCode));
    }

    @Override
    public String getTicketQrBase64(Ticket ticket) {
        return QrCodeUtil.generateQrCodeBase64(ticket.getQrPayload(), 250, 250);
    }

    @Override
    public TicketVerificationResponse verifyTicket(String identifier, User verifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return TicketVerificationResponse.builder()
                    .valid(false)
                    .message("Please enter a valid Booking Number or Ticket Code.")
                    .build();
        }

        String search = identifier.trim();
        Ticket ticket = ticketRepository.findByTicketCode(search)
                .or(() -> ticketRepository.findByBookingBookingNumber(search))
                .orElse(null);

        if (ticket == null) {
            return TicketVerificationResponse.builder()
                    .valid(false)
                    .message("No ticket found matching identifier: " + search)
                    .build();
        }

        Booking booking = ticket.getBooking();
        List<String> seatNumbers = booking.getBookingSeats().stream()
                .map(BookingSeat::getSeatNumber)
                .collect(Collectors.toList());

        TicketVerificationResponse.TicketVerificationResponseBuilder response = TicketVerificationResponse.builder()
                .ticketCode(ticket.getTicketCode())
                .bookingNumber(booking.getBookingNumber())
                .movieTitle(booking.getShow().getMovie().getTitle())
                .theatreName(booking.getShow().getTheatre().getTheatreName())
                .screenName(booking.getShow().getScreen().getScreenName())
                .showDate(booking.getShow().getShowDate())
                .showStartTime(booking.getShow().getStartTime())
                .seatNumbers(seatNumbers)
                .amount(booking.getTotalAmount())
                .customerName(booking.getUser().getFullName())
                .customerPhone(booking.getUser().getPhoneNumber());

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            return response
                    .valid(false)
                    .message("INVALID: This booking was CANCELLED and refunded.")
                    .build();
        }

        if (booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            return response
                    .valid(false)
                    .message("INVALID: Booking status is " + booking.getBookingStatus())
                    .build();
        }

        boolean wasAlreadyVerified = ticket.isVerified();
        LocalDateTime previousVerifiedAt = ticket.getVerifiedAt();

        // Mark as verified
        ticket.setVerified(true);
        ticket.setVerifiedAt(LocalDateTime.now());
        ticket.setVerifiedBy(verifier);
        ticketRepository.save(ticket);

        return response
                .valid(true)
                .alreadyVerified(wasAlreadyVerified)
                .verifiedAt(wasAlreadyVerified ? previousVerifiedAt : ticket.getVerifiedAt())
                .message(wasAlreadyVerified ? "ALREADY CHECKED IN at " + previousVerifiedAt : "VERIFIED & ADMITTED SUCCESSFULLY")
                .build();
    }
}
