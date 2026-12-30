package com.ciniticket.controller.user;

import com.ciniticket.dto.BookingResponseDto;
import com.ciniticket.dto.PaymentRequest;
import com.ciniticket.dto.SeatSelectionRequest;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.*;
import com.ciniticket.enums.PaymentMethod;
import com.ciniticket.exception.PaymentFailedException;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.BookingService;
import com.ciniticket.service.CityService;
import com.ciniticket.service.ShowService;
import com.ciniticket.service.TicketService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class UserBookingController {

    @Autowired
    private ShowService showService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private CityService cityService;

    @GetMapping("/booking/seat-selection/{showId}")
    public String showSeatSelectionPage(@PathVariable("showId") Long showId, Model model, HttpSession session) {
        Show show = showService.getShowById(showId);
        List<ShowSeat> showSeats = showService.getShowSeats(showId);

        // Group seats by Row for clean cinema grid rendering
        Map<String, List<ShowSeat>> seatsByRow = showSeats.stream()
                .collect(Collectors.groupingBy(ss -> ss.getSeat().getRowLabel(), LinkedHashMap::new, Collectors.toList()));

        // Distinct seat categories present in this screen
        List<SeatCategory> categories = showSeats.stream()
                .map(ss -> ss.getSeat().getCategory())
                .distinct()
                .sorted(Comparator.comparing(SeatCategory::getDisplayOrder))
                .collect(Collectors.toList());

        UserSessionDto user = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long currentUserId = (user != null) ? user.getUserId() : null;

        model.addAttribute("show", show);
        model.addAttribute("seatsByRow", seatsByRow);
        model.addAttribute("categories", categories);
        model.addAttribute("currentUserId", currentUserId);
        model.addAttribute("seatSelectionRequest", new SeatSelectionRequest());
        model.addAttribute("cities", cityService.getAllActiveCities());

        return "user/seat-selection";
    }

    @PostMapping("/booking/lock-seats")
    public String lockSeatsAndProceed(@RequestParam("showId") Long showId,
                                      @RequestParam("selectedSeatIds") List<Long> selectedSeatIds,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        UserSessionDto user = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (user == null) {
            session.setAttribute("REDIRECT_AFTER_LOGIN", "/booking/seat-selection/" + showId);
            return "redirect:/login?error=auth_required";
        }

        if (selectedSeatIds == null || selectedSeatIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select at least one seat to proceed.");
            return "redirect:/booking/seat-selection/" + showId;
        }

        try {
            Booking booking = bookingService.initiateBooking(showId, selectedSeatIds, user.getUserId());
            return "redirect:/booking/summary/" + booking.getId();
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/booking/seat-selection/" + showId;
        }
    }

    @GetMapping("/booking/summary/{bookingId}")
    public String showBookingSummary(@PathVariable("bookingId") Long bookingId, Model model, HttpSession session) {
        UserSessionDto user = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        BookingResponseDto booking = bookingService.getBookingResponseDto(bookingId);

        model.addAttribute("booking", booking);
        model.addAttribute("cities", cityService.getAllActiveCities());
        return "user/booking-summary";
    }

    @GetMapping("/payment/checkout/{bookingId}")
    public String showPaymentPage(@PathVariable("bookingId") Long bookingId, Model model, HttpSession session) {
        UserSessionDto user = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        BookingResponseDto booking = bookingService.getBookingResponseDto(bookingId);

        PaymentRequest paymentRequest = PaymentRequest.builder()
                .bookingId(bookingId)
                .paymentMethod(PaymentMethod.UPI)
                .simulatedOutcome("SUCCESS")
                .build();

        model.addAttribute("booking", booking);
        model.addAttribute("paymentRequest", paymentRequest);
        model.addAttribute("cities", cityService.getAllActiveCities());
        return "user/payment";
    }

    @PostMapping("/payment/process")
    public String processPayment(@Valid @ModelAttribute("paymentRequest") PaymentRequest paymentRequest,
                                 BindingResult bindingResult,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        UserSessionDto user = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);

        try {
            Booking booking = bookingService.confirmBookingPayment(paymentRequest.getBookingId(), paymentRequest, user.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Payment successful! Your ticket is confirmed.");
            return "redirect:/booking/ticket/" + booking.getId();
        } catch (PaymentFailedException pfe) {
            redirectAttributes.addFlashAttribute("errorMessage", pfe.getMessage());
            return "redirect:/booking/summary/" + paymentRequest.getBookingId();
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Payment failed: " + ex.getMessage());
            return "redirect:/booking/summary/" + paymentRequest.getBookingId();
        }
    }

    @GetMapping("/booking/ticket/{bookingId}")
    public String showTicket(@PathVariable("bookingId") Long bookingId, Model model, HttpSession session) {
        BookingResponseDto booking = bookingService.getBookingResponseDto(bookingId);
        model.addAttribute("booking", booking);
        model.addAttribute("cities", cityService.getAllActiveCities());
        return "user/ticket";
    }
}
