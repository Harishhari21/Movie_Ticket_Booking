package com.ciniticket.entity;

import com.ciniticket.enums.MovieStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "MOVIES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "movies_seq")
    @SequenceGenerator(name = "movies_seq", sequenceName = "MOVIES_SEQ", allocationSize = 1)
    @Column(name = "movie_id")
    private Long id;

    @Column(name = "title", length = 150, nullable = false)
    private String title;

    @Column(name = "description", length = 4000)
    private String description;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "release_date", nullable = false)
    private LocalDate releaseDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "language_id", nullable = false)
    private Language language;

    @Column(name = "certificate", length = 10, nullable = false)
    private String certificate; // U, UA, A, S

    @Column(name = "poster_url", length = 4000)
    private String posterUrl;

    @Column(name = "trailer_url", length = 4000)
    private String trailerUrl;

    @Column(name = "director", length = 100)
    private String director;

    @Column(name = "cast_members", length = 255)
    private String castMembers;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    @Builder.Default
    private MovieStatus status = MovieStatus.NOW_SHOWING;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "MOVIE_GENRES",
        joinColumns = @JoinColumn(name = "movie_id"),
        inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    @Builder.Default
    private Set<Genre> genres = new HashSet<>();

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
