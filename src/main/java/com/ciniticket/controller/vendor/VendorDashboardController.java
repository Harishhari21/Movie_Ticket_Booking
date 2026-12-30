package com.ciniticket.controller.vendor;

import com.ciniticket.dto.BookingResponseDto;
import com.ciniticket.dto.DashboardStatsDto;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.Show;
import com.ciniticket.entity.Theatre;
import com.ciniticket.entity.Vendor;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.BookingService;
import com.ciniticket.service.ReportService;
import com.ciniticket.service.ShowService;
import com.ciniticket.service.TheatreService;
import com.ciniticket.service.VendorService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/vendor")
public class VendorDashboardController {

    @Autowired
    private VendorService vendorService;

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private ShowService showService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ReportService reportService;

    private Vendor resolveVendor(UserSessionDto userSession) {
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

    @GetMapping("/dashboard")
    public String showVendorDashboard(HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Vendor vendor = resolveVendor(userSession);

        if (vendor == null) {
            return "redirect:/vendor/pending";
        }

        DashboardStatsDto stats = reportService.getVendorDashboardStats(vendor.getId());
        List<Theatre> theatres = theatreService.getTheatresByVendor(vendor.getId());
        List<Show> shows = showService.getShowsByVendor(vendor.getId());
        List<BookingResponseDto> recentBookings = bookingService.getVendorBookings(vendor.getId());

        model.addAttribute("vendor", vendor);
        model.addAttribute("stats", stats);
        model.addAttribute("theatres", theatres);
        model.addAttribute("shows", shows);
        model.addAttribute("seatStatsMap", showService.getShowSeatStatsMap(shows));
        model.addAttribute("recentBookings", recentBookings);

        return "vendor/dashboard";
    }
}
