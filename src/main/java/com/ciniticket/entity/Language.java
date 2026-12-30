package com.ciniticket.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "LANGUAGES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Language {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "languages_seq")
    @SequenceGenerator(name = "languages_seq", sequenceName = "LANGUAGES_SEQ", allocationSize = 1)
    @Column(name = "language_id")
    private Long id;

    @Column(name = "language_name", length = 50, nullable = false, unique = true)
    private String languageName;

    public Language(String languageName) {
        this.languageName = languageName;
    }
}
