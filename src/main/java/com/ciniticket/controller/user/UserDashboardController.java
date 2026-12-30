package com.ciniticket.controller.user;

import com.ciniticket.dto.BookingResponseDto;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.User;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.BookingService;
import com.ciniticket.service.CityService;
import com.ciniticket.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class UserDashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private CityService cityService;

    @GetMapping("/user/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        User user = userService.getUserById(userSession.getUserId());
        List<BookingResponseDto> bookings = bookingService.getUserBookings(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("bookings", bookings);
        model.addAttribute("totalBookings", bookings.size());
        model.addAttribute("cities", cityService.getAllActiveCities());

        return "user/dashboard";
    }

    @GetMapping("/user/history")
    public String showBookingHistory(HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        List<BookingResponseDto> bookings = bookingService.getUserBookings(userSession.getUserId());

        model.addAttribute("bookings", bookings);
        model.addAttribute("cities", cityService.getAllActiveCities());
        return "user/history";
    }

    @PostMapping("/user/cancel/{bookingId}")
    public String cancelBooking(@PathVariable("bookingId") Long bookingId,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);

        try {
            bookingService.cancelBooking(bookingId, userSession.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Booking cancelled successfully. Simulated refund has been initiated.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/user/history";
    }
}
