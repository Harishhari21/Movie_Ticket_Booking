package com.ciniticket.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketVerificationResponse {
    private boolean valid;
    private String message;
    private String ticketCode;
    private String bookingNumber;
    private String movieTitle;
    private String theatreName;
    private String screenName;
    private LocalDate showDate;
    private LocalDateTime showStartTime;
    private List<String> seatNumbers;
    private BigDecimal amount;
    private String customerName;
    private String customerPhone;
    private boolean alreadyVerified;
    private LocalDateTime verifiedAt;
}
