package com.ciniticket.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "SEAT_CATEGORIES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seat_categories_seq")
    @SequenceGenerator(name = "seat_categories_seq", sequenceName = "SEAT_CATEGORIES_SEQ", allocationSize = 1)
    @Column(name = "category_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theatre_id", nullable = false)
    private Theatre theatre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id")
    private Screen screen;

    @Column(name = "category_name", length = 50, nullable = false)
    private String categoryName; // Silver, Gold, Platinum, Recliner, Balcony, Bench

    @Column(name = "default_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal defaultPrice;

    @Builder.Default
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 1;

    @Builder.Default
    @Column(name = "color_code", length = 20)
    private String colorCode = "#10b981";
}
