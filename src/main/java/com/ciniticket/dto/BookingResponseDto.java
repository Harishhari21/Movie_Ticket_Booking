package com.ciniticket.dto;

import com.ciniticket.enums.BookingStatus;
import com.ciniticket.enums.PaymentStatus;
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
public class BookingResponseDto {
    private Long bookingId;
    private String bookingNumber;
    private String userName;
    private String userEmail;
    private String userPhone;
    private String movieTitle;
    private String posterUrl;
    private String theatreName;
    private String screenName;
    private String cityName;
    private LocalDate showDate;
    private LocalDateTime showStartTime;
    private LocalDateTime showEndTime;
    private List<String> seatNumbers;
    private List<String> seatCategories;
    private Integer totalSeats;
    private BigDecimal totalAmount;
    private BookingStatus bookingStatus;
    private PaymentStatus paymentStatus;
    private String transactionId;
    private String ticketCode;
    private String qrBase64;
    private boolean eligibleForCancellation;
    private boolean showActive;
    private LocalDateTime bookingTime;
}
