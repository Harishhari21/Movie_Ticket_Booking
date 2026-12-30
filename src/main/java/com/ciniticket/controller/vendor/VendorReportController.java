package com.ciniticket.controller.vendor;

import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.Vendor;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.ReportService;
import com.ciniticket.service.VendorService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Controller
@RequestMapping("/vendor")
public class VendorReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private VendorService vendorService;

    private Vendor resolveVendor(HttpSession session) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (userSession == null) return null;
        if (userSession.getVendorId() != null) {
            try {
                return vendorService.getVendorById(userSession.getVendorId());
            } catch (Exception ignored) {}
        }
        try {
            Vendor v = vendorService.getVendorByUserId(userSession.getUserId());
            if (v != null) {
                userSession.setVendorId(v.getId());
                return v;
            }
        } catch (Exception ignored) {}
        return null;
    }

    @GetMapping("/reports")
    public String showVendorReports(@RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                    @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                    HttpSession session,
                                    Model model) {
        Vendor vendor = resolveVendor(session);
        if (vendor == null) {
            return "redirect:/vendor/pending";
        }
        model.addAttribute("vendor", vendor);
        model.addAttribute("report", reportService.getVendorFinancialReport(vendor.getId(), startDate, endDate));
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "vendor/reports";
    }

    @GetMapping("/reports/export")
    public ResponseEntity<byte[]> exportVendorReportsCsv(
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpSession session) {
        Vendor vendor = resolveVendor(session);
        if (vendor == null) {
            return ResponseEntity.status(403).build();
        }
        String csv = reportService.exportFinancialReportCsv(vendor.getId(), startDate, endDate);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ciniticket-vendor-financial-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
