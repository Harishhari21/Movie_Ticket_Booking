package com.ciniticket.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "BOOKING_SEATS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "booking_seats_seq")
    @SequenceGenerator(name = "booking_seats_seq", sequenceName = "BOOKING_SEATS_SEQ", allocationSize = 1)
    @Column(name = "booking_seat_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_seat_id", nullable = false)
    private ShowSeat showSeat;

    @Column(name = "seat_number", length = 10, nullable = false)
    private String seatNumber;

    @Column(name = "category_name", length = 50, nullable = false)
    private String categoryName;

    @Column(name = "price_charged", precision = 10, scale = 2, nullable = false)
    private BigDecimal priceCharged;
}
