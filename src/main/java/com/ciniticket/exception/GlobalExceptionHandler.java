package com.ciniticket.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(UnauthorizedAccessException.class)
    public String handleUnauthorizedAccess(UnauthorizedAccessException ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        log.warn("Unauthorized access attempt: {} on URI: {}", ex.getMessage(), request.getRequestURI());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/login";
    }

    @ExceptionHandler(SeatNotAvailableException.class)
    public String handleSeatNotAvailable(SeatNotAvailableException ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        log.warn("Seat availability conflict: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        String referer = request.getHeader("Referer");
        return referer != null ? "redirect:" + referer : "redirect:/movies";
    }

    @ExceptionHandler(CancellationNotAllowedException.class)
    public String handleCancellationNotAllowed(CancellationNotAllowedException ex, RedirectAttributes redirectAttributes) {
        log.warn("Cancellation rejected: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/user/history";
    }

    @ExceptionHandler(ShowConflictException.class)
    public String handleShowConflict(ShowConflictException ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        log.warn("Show schedule conflict: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        String referer = request.getHeader("Referer");
        return referer != null ? "redirect:" + referer : "redirect:/vendor/shows";
    }

    @ExceptionHandler({
        UserNotFoundException.class,
        VendorNotFoundException.class,
        MovieNotFoundException.class,
        TheatreNotFoundException.class,
        ScreenNotFoundException.class,
        ShowNotFoundException.class,
        BookingNotFoundException.class
    })
    public String handleResourceNotFound(RuntimeException ex, Model model) {
        log.error("Resource not found exception: {}", ex.getMessage());
        model.addAttribute("errorTitle", "Item Not Found");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("statusCode", 404);
        return "common/error";
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.NOT_FOUND)
    public void handleNoResourceFound(org.springframework.web.servlet.resource.NoResourceFoundException ex) {
        // Silently return 404 for missing static resources like /favicon.ico without spamming error logs
    }

    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model, HttpServletRequest request) {
        log.error("Unhandled system exception on {}: ", request.getRequestURI(), ex);
        model.addAttribute("errorTitle", "Something Went Wrong");
        model.addAttribute("errorMessage", ex.getMessage() != null ? ex.getMessage() : ex.getClass().getName());
        model.addAttribute("statusCode", 500);
        return "common/error";
    }
}
