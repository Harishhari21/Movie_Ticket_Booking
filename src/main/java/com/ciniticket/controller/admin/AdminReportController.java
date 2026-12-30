package com.ciniticket.controller.admin;

import com.ciniticket.dto.DashboardStatsDto;
import com.ciniticket.dto.TicketVerificationResponse;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.User;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.BookingService;
import com.ciniticket.service.ReportService;
import com.ciniticket.service.TicketService;
import com.ciniticket.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
public class AdminReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private UserService userService;

    @GetMapping("/reports")
    public String showReports(@RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                              @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                              Model model) {
        DashboardStatsDto stats = reportService.getAdminDashboardStats();
        model.addAttribute("stats", stats);
        model.addAttribute("report", reportService.getAdminFinancialReport(startDate, endDate));
        model.addAttribute("bookings", bookingService.getAllBookings());
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "admin/reports";
    }

    @GetMapping("/reports/export")
    public ResponseEntity<byte[]> exportReportsCsv(
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        String csv = reportService.exportFinancialReportCsv(null, startDate, endDate);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ciniticket-admin-financial-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/verify")
    public String showVerifyPage() {
        return "admin/verify-ticket";
    }

    @PostMapping("/verify")
    public String verifyTicket(@RequestParam("identifier") String identifier,
                               HttpSession session,
                               Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        User verifier = userService.getUserById(userSession.getUserId());

        TicketVerificationResponse result = ticketService.verifyTicket(identifier, verifier);

        model.addAttribute("result", result);
        model.addAttribute("searchedIdentifier", identifier);

        return "admin/verify-ticket";
    }
}
