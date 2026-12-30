package com.ciniticket.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "SEATS", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"screen_id", "seat_number"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seats_seq")
    @SequenceGenerator(name = "seats_seq", sequenceName = "SEATS_SEQ", allocationSize = 1)
    @Column(name = "seat_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private SeatCategory category;

    @Column(name = "row_label", length = 5, nullable = false)
    private String rowLabel; // 'A', 'B', etc.

    @Column(name = "column_number", nullable = false)
    private Integer columnNumber; // 1, 2, etc.

    @Column(name = "seat_number", length = 10, nullable = false)
    private String seatNumber; // 'A1', 'A2', etc.

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;
}
