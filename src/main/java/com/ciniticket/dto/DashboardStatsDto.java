package com.ciniticket.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDto {
    // Admin metrics
    private long totalUsers;
    private long totalVendors;
    private long pendingVendors;
    private long totalMovies;
    private long totalTheatres;
    private long totalScreens;
    private long totalShows;
    private long totalBookings;
    private long confirmedBookings;
    private long cancelledBookings;
    private BigDecimal totalRevenue;
    private long totalTicketsSold;

    // Vendor metrics
    private long vendorTheatres;
    private long vendorScreens;
    private long vendorTodaysShows;
    private long vendorTodaysBookings;
    private long vendorTicketsSold;
    private BigDecimal vendorRevenue;
}
