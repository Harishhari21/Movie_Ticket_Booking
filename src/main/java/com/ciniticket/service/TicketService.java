package com.ciniticket.service;

import com.ciniticket.dto.TicketVerificationResponse;
import com.ciniticket.entity.Booking;
import com.ciniticket.entity.Ticket;
import com.ciniticket.entity.User;

public interface TicketService {
    Ticket generateTicket(Booking booking);
    Ticket getTicketByBookingId(Long bookingId);
    Ticket getTicketByCode(String ticketCode);
    String getTicketQrBase64(Ticket ticket);
    TicketVerificationResponse verifyTicket(String identifier, User verifier);
}
