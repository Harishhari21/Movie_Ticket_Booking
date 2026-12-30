package com.ciniticket.repository;

import com.ciniticket.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByTicketCode(String ticketCode);
    Optional<Ticket> findByBookingId(Long bookingId);
    Optional<Ticket> findByBookingBookingNumber(String bookingNumber);
}
