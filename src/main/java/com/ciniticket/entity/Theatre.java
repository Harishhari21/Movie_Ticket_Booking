package com.ciniticket.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "THEATRES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Theatre {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "theatres_seq")
    @SequenceGenerator(name = "theatres_seq", sequenceName = "THEATRES_SEQ", allocationSize = 1)
    @Column(name = "theatre_id")
    private Long id;

    @Column(name = "theatre_name", length = 150, nullable = false)
    private String theatreName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    @Column(name = "address_line", length = 255, nullable = false)
    private String addressLine;

    @Column(name = "state_name", length = 100, nullable = false)
    private String stateName;

    @Column(name = "pincode", length = 10, nullable = false)
    private String pincode;

    @Column(name = "contact_phone", length = 20, nullable = false)
    private String contactPhone;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "theatre", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Screen> screens = new ArrayList<>();

    @OneToMany(mappedBy = "theatre", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SeatCategory> seatCategories = new ArrayList<>();
}
