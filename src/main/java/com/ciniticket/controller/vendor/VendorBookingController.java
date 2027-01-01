package com.ciniticket.controller.vendor;

import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.Vendor;
import com.ciniticket.dto.BookingSummaryDto;
import com.ciniticket.enums.BookingStatus;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.BookingService;
import com.ciniticket.service.MovieService;
import com.ciniticket.service.ScreenService;
import com.ciniticket.util.BookingPeriodUtil;
import com.ciniticket.service.TheatreService;
import com.ciniticket.service.VendorService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Arrays;

@Controller
@RequestMapping("/vendor")
public class VendorBookingController {

    private static final int PAGE_SIZE = 20;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private MovieService movieService;

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private ScreenService screenService;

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

    @GetMapping("/bookings")
    public String listBookings(@RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "movieId", required = false) Long movieId,
                               @RequestParam(value = "theatreId", required = false) Long theatreId,
                               @RequestParam(value = "screenId", required = false) Long screenId,
                               @RequestParam(value = "period", required = false) String period,
                               @RequestParam(value = "status", required = false) BookingStatus status,
                               @RequestParam(value = "startDate", required = false)
                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                               @RequestParam(value = "endDate", required = false)
                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                               @RequestParam(value = "page", defaultValue = "0") int page,
                               HttpSession session,
                               Model model) {
        Vendor vendor = resolveVendor(session);
        if (vendor == null) {
            return "redirect:/vendor/pending";
        }
        // Only this vendor's theatres are offered; the service query also
        // restricts results to the vendor, so a foreign theatreId yields none.
        model.addAttribute("vendor", vendor);
        if (status != BookingStatus.CONFIRMED && status != BookingStatus.FAILED) status = null;
        String normalizedPeriod = BookingPeriodUtil.normalize(period);
        LocalDate[] range = BookingPeriodUtil.resolve(normalizedPeriod, startDate, endDate);
        BookingSummaryDto summary = bookingService.getVendorBookingsFiltered(
                vendor.getId(), keyword, movieId, theatreId, screenId, status, range[0], range[1],
                PageRequest.of(Math.max(page, 0), PAGE_SIZE));
        model.addAttribute("summary", summary);
        int lastPage = Math.max(0, summary.getBookings().getTotalPages() - 1);
        int currentPage = Math.min(summary.getBookings().getNumber(), lastPage);
        model.addAttribute("pageStart", Math.max(0, currentPage - 2));
        model.addAttribute("pageEnd", Math.min(lastPage, currentPage + 2));
        model.addAttribute("movies", movieService.getAllMovies());
        model.addAttribute("theatres", theatreService.getTheatresByVendor(vendor.getId()));
        model.addAttribute("screens", screenService.getScreensByVendor(vendor.getId()));
        model.addAttribute("statuses", Arrays.stream(BookingStatus.values())
                .filter(s -> s == BookingStatus.CONFIRMED || s == BookingStatus.FAILED).toArray(BookingStatus[]::new));
        model.addAttribute("keyword", keyword);
        model.addAttribute("movieId", movieId);
        model.addAttribute("theatreId", theatreId);
        model.addAttribute("screenId", screenId);
        model.addAttribute("period", normalizedPeriod);
        model.addAttribute("status", status);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("bookingsBaseUrl", "/vendor/bookings");
        return "vendor/bookings";
    }
}
