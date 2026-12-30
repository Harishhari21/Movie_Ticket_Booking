package com.ciniticket.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "CITIES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class City {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cities_seq")
    @SequenceGenerator(name = "cities_seq", sequenceName = "CITIES_SEQ", allocationSize = 1)
    @Column(name = "city_id")
    private Long id;

    @Column(name = "city_name", length = 100, nullable = false, unique = true)
    private String cityName;

    @Column(name = "state_name", length = 100, nullable = false)
    private String stateName;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "city", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Theatre> theatres = new ArrayList<>();
}
