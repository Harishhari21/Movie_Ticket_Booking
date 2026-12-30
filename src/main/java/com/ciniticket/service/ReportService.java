package com.ciniticket.service;

import com.ciniticket.dto.DashboardStatsDto;
import com.ciniticket.dto.FinancialReportDto;

import java.time.LocalDate;

public interface ReportService {
    DashboardStatsDto getAdminDashboardStats();
    DashboardStatsDto getVendorDashboardStats(Long vendorId);
    FinancialReportDto getAdminFinancialReport(LocalDate startDate, LocalDate endDate);
    FinancialReportDto getVendorFinancialReport(Long vendorId, LocalDate startDate, LocalDate endDate);
    String exportFinancialReportCsv(Long vendorId, LocalDate startDate, LocalDate endDate);
}
