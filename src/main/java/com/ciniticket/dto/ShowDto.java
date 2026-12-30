package com.ciniticket.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShowDto {

    private Long id;

    @NotNull(message = "Movie is required")
    private Long movieId;

    @NotNull(message = "Theatre is required")
    private Long theatreId;

    @NotNull(message = "Screen is required")
    private Long screenId;

    @NotNull(message = "Show date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate showDate;

    @NotNull(message = "Show start time is required")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime startTime;
}
