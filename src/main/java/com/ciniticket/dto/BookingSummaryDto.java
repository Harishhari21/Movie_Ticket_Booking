package com.ciniticket.dto;

import lombok.*;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingSummaryDto {
    private Page<BookingResponseDto> bookings;
    private long totalBookings;
    private long totalTickets;
    private BigDecimal totalAmount;
    private BigDecimal confirmedAmount;
}
