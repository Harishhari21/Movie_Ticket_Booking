package com.ciniticket.entity;

import com.ciniticket.enums.SeatStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "SHOW_SEATS", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"show_id", "seat_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShowSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "show_seats_seq")
    @SequenceGenerator(name = "show_seats_seq", sequenceName = "SHOW_SEATS_SEQ", allocationSize = 1)
    @Column(name = "show_seat_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(name = "price", precision = 10, scale = 2, nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_status", length = 20, nullable = false)
    @Builder.Default
    private SeatStatus seatStatus = SeatStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locked_by_user_id")
    private User lockedByUser;

    @Column(name = "lock_expiry_time")
    private LocalDateTime lockExpiryTime;

    @Version
    @Column(name = "version", nullable = false)
    @Builder.Default
    private Long version = 0L;

    public boolean isCurrentlyLocked() {
        return seatStatus == SeatStatus.LOCKED && 
               lockExpiryTime != null && 
               lockExpiryTime.isAfter(LocalDateTime.now());
    }

    public boolean isAvailableForUser(Long userId) {
        if (seatStatus == SeatStatus.AVAILABLE) {
            return true;
        }
        if (seatStatus == SeatStatus.LOCKED) {
            if (lockExpiryTime == null || lockExpiryTime.isBefore(LocalDateTime.now())) {
                return true; // Expired lock
            }
            return lockedByUser != null && lockedByUser.getId().equals(userId);
        }
        return false;
    }
}
