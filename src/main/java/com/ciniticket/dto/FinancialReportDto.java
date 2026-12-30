package com.ciniticket.dto;

import com.ciniticket.enums.BookingStatus;
import com.ciniticket.enums.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialReportDto {

    private BigDecimal theatrePercentage;     // 60.00
    private BigDecimal movieAdminPercentage;  // 40.00

    private long confirmedBookingsCount;
    private long cancelledBookingsCount;
    private long totalTicketsSold;

    private BigDecimal grossRevenue;          // 100% confirmed
    private BigDecimal refundedAmount;        // Cancelled / Refunded total
    private BigDecimal theatreShareAmount;    // 60%
    private BigDecimal movieAdminShareAmount; // 40%

    private BigDecimal todayRevenue;
    private BigDecimal todayTheatreShare;
    private BigDecimal todayMovieShare;

    private BigDecimal monthlyRevenue;
    private BigDecimal monthlyTheatreShare;
    private BigDecimal monthlyMovieShare;

    private List<BreakdownRow> theatreBreakdown;
    private List<BreakdownRow> movieBreakdown;
    private List<BookingRow> transactions;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BreakdownRow {
        private String title;
        private String subtitle;
        private long bookingCount;
        private long ticketsSold;
        private BigDecimal grossRevenue;
        private BigDecimal theatreShare60;
        private BigDecimal movieAdminShare40;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookingRow {
        private String bookingNumber;
        private LocalDateTime bookingTime;
        private String movieTitle;
        private String theatreName;
        private String cityName;
        private Integer totalSeats;
        private BigDecimal totalAmount;
        private BigDecimal theatreShare60;
        private BigDecimal movieAdminShare40;
        private BookingStatus bookingStatus;
        private PaymentStatus paymentStatus;
    }
}
