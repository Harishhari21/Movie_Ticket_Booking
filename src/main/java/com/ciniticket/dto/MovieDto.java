package com.ciniticket.dto;

import com.ciniticket.enums.MovieStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieDto {

    private Long id;

    @NotBlank(message = "Movie title is required")
    private String title;

    private String description;

    @NotNull(message = "Duration in minutes is required")
    @Min(value = 1, message = "Duration must be greater than 0 minutes")
    private Integer durationMinutes;

    @NotNull(message = "Release date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate releaseDate;

    @NotNull(message = "Language is required")
    private Long languageId;

    @NotBlank(message = "Certificate is required (e.g. U, UA, A)")
    private String certificate;

    private String posterUrl;
    private String trailerUrl;
    private String director;
    private String castMembers;

    @NotNull(message = "Status is required")
    private MovieStatus status;

    @NotEmpty(message = "Select at least one genre")
    private Set<Long> genreIds;
}
