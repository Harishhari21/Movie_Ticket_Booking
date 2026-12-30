package com.ciniticket.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "GENRES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "genres_seq")
    @SequenceGenerator(name = "genres_seq", sequenceName = "GENRES_SEQ", allocationSize = 1)
    @Column(name = "genre_id")
    private Long id;

    @Column(name = "genre_name", length = 50, nullable = false, unique = true)
    private String genreName;

    public Genre(String genreName) {
        this.genreName = genreName;
    }
}
