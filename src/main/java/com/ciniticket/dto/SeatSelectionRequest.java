package com.ciniticket.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatSelectionRequest {

    @NotNull(message = "Show ID is required")
    private Long showId;

    @NotEmpty(message = "Select at least one seat")
    private List<Long> showSeatIds;
}
