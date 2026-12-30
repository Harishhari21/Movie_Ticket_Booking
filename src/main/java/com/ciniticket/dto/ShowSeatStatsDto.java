package com.ciniticket.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShowSeatStatsDto {
    private long totalSeats;
    private long bookedSeats;
    private long blockedSeats;
    private long lockedSeats;
    private long availableSeats;

    public int getBookedPercentage() {
        if (totalSeats <= 0) return 0;
        return (int) Math.min(100, Math.round((bookedSeats * 100.0) / totalSeats));
    }
}
