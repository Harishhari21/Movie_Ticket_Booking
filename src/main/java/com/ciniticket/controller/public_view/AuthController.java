package com.ciniticket.controller.public_view;

import com.ciniticket.dto.LoginDto;
import com.ciniticket.dto.UserRegisterDto;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.dto.VendorRegisterDto;
import com.ciniticket.entity.City;
import com.ciniticket.enums.RoleName;
import com.ciniticket.enums.VendorStatus;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.CityService;
import com.ciniticket.service.UserService;
import com.ciniticket.service.VendorService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private VendorService vendorService;

    @Autowired
    private CityService cityService;

    @GetMapping("/login")
    public String showLoginPage(@RequestParam(value = "error", required = false) String error,
                                @RequestParam(value = "logout", required = false) String logout,
                                Model model,
                                HttpSession session) {
        // If already logged in, redirect to appropriate portal
        UserSessionDto loggedInUser = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (loggedInUser != null) {
            return redirectBasedOnRole(loggedInUser);
        }

        if (error != null) {
            if ("auth_required".equals(error)) {
                model.addAttribute("errorMessage", "Please log in to proceed.");
            } else if ("unauthorized_admin".equals(error)) {
                model.addAttribute("errorMessage", "Administrator privileges required.");
            } else if ("unauthorized_vendor".equals(error)) {
                model.addAttribute("errorMessage", "Vendor account required.");
            } else if ("vendor_rejected".equals(error)) {
                model.addAttribute("errorMessage", "Your vendor application was rejected. Please contact support.");
            } else if ("vendor_blocked".equals(error)) {
                model.addAttribute("errorMessage", "Your vendor account has been suspended.");
            } else if ("session_expired".equals(error)) {
                model.addAttribute("errorMessage", "Your session has expired due to server restart. Please sign in again.");
            } else {
                model.addAttribute("errorMessage", "Invalid credentials. Please try again.");
            }
        }

        if (logout != null) {
            model.addAttribute("successMessage", "You have been successfully logged out.");
        }

        model.addAttribute("loginDto", new LoginDto());
        return "public/login";
    }

    @PostMapping("/login")
    public String processLogin(@Valid @ModelAttribute("loginDto") LoginDto loginDto,
                               BindingResult bindingResult,
                               HttpSession session,
                               Model model) {
        if (bindingResult.hasErrors()) {
            return "public/login";
        }

        try {
            UserSessionDto userSession = userService.authenticate(loginDto);
            session.setAttribute(AuthInterceptor.SESSION_USER_KEY, userSession);

            // Sync session city to the user's registered city unless user explicitly chose one manually
            if (session.getAttribute("SELECTED_CITY_MANUAL") == null && userSession.getSelectedCity() != null) {
                cityService.getAllActiveCities().stream()
                        .filter(c -> c.getCityName().equalsIgnoreCase(userSession.getSelectedCity().trim()))
                        .findFirst()
                        .ifPresent(c -> {
                            session.setAttribute("SELECTED_CITY_ID", c.getId());
                            session.setAttribute("SELECTED_CITY_NAME", c.getCityName());
                        });
            }

            // Check if there was a preserved redirect target
            String redirectUrl = (String) session.getAttribute("REDIRECT_AFTER_LOGIN");
            if (redirectUrl != null) {
                session.removeAttribute("REDIRECT_AFTER_LOGIN");
                return "redirect:" + redirectUrl;
            }

            return redirectBasedOnRole(userSession);
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "public/login";
        }
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model, HttpSession session) {
        if (session.getAttribute(AuthInterceptor.SESSION_USER_KEY) != null) {
            return "redirect:/";
        }
        List<City> cities = cityService.getAllActiveCities();
        model.addAttribute("cities", cities);
        model.addAttribute("userRegisterDto", new UserRegisterDto());
        return "public/register";
    }

    @PostMapping("/register")
    public String processRegister(@Valid @ModelAttribute("userRegisterDto") UserRegisterDto registerDto,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (registerDto.getPassword() != null && !registerDto.getPassword().equals(registerDto.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.confirmPassword", "Passwords do not match");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("cities", cityService.getAllActiveCities());
            return "public/register";
        }

        try {
            userService.registerCustomer(registerDto);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful! You can now log in.");
            return "redirect:/login";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("cities", cityService.getAllActiveCities());
            return "public/register";
        }
    }

    @GetMapping("/vendor/register")
    public String showVendorRegisterPage(Model model, HttpSession session) {
        if (session.getAttribute(AuthInterceptor.SESSION_USER_KEY) != null) {
            return "redirect:/";
        }
        model.addAttribute("vendorRegisterDto", new VendorRegisterDto());
        return "public/vendor-register";
    }

    @PostMapping("/vendor/register")
    public String processVendorRegister(@Valid @ModelAttribute("vendorRegisterDto") VendorRegisterDto registerDto,
                                        BindingResult bindingResult,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
        if (registerDto.getPassword() != null && !registerDto.getPassword().equals(registerDto.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.confirmPassword", "Passwords do not match");
        }

        if (bindingResult.hasErrors()) {
            return "public/vendor-register";
        }

        try {
            vendorService.registerVendor(registerDto);
            redirectAttributes.addFlashAttribute("successMessage", "Vendor application submitted successfully! Your account is pending administrator review.");
            return "redirect:/vendor/pending";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "public/vendor-register";
        }
    }

    @GetMapping("/vendor/pending")
    public String showVendorPendingPage() {
        return "vendor/pending";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "public/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email,
                                        HttpSession session,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
        try {
            userService.requestPasswordResetOtp(email);
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("email", email);
            return "public/forgot-password";
        }
        session.setAttribute("resetEmail", email.trim().toLowerCase());
        redirectAttributes.addFlashAttribute("successMessage",
                "If this email is registered, an OTP has been sent to it. OTP is valid for 10 minutes.");
        return "redirect:/reset-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(HttpSession session, Model model) {
        Object resetEmail = session.getAttribute("resetEmail");
        if (resetEmail == null) {
            return "redirect:/forgot-password";
        }
        model.addAttribute("resetEmail", resetEmail);
        return "public/reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@RequestParam("otp") String otp,
                                       @RequestParam("newPassword") String newPassword,
                                       @RequestParam("confirmPassword") String confirmPassword,
                                       HttpSession session,
                                       Model model,
                                       RedirectAttributes redirectAttributes) {
        Object resetEmail = session.getAttribute("resetEmail");
        if (resetEmail == null) {
            return "redirect:/forgot-password";
        }
        model.addAttribute("resetEmail", resetEmail);
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 50) {
            model.addAttribute("errorMessage", "Password must be at least 6 characters.");
            return "public/reset-password";
        }
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "Passwords do not match.");
            return "public/reset-password";
        }
        try {
            userService.resetPasswordWithOtp(resetEmail.toString(), otp, newPassword);
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "public/reset-password";
        }
        session.removeAttribute("resetEmail");
        redirectAttributes.addFlashAttribute("successMessage",
                "Password reset successful! Please login with your new password.");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login?logout=true";
    }

    private String redirectBasedOnRole(UserSessionDto user) {
        if (RoleName.ROLE_ADMIN.equals(user.getRole())) {
            return "redirect:/admin/dashboard";
        } else if (RoleName.ROLE_VENDOR.equals(user.getRole())) {
            if (VendorStatus.PENDING.equals(user.getVendorStatus())) {
                return "redirect:/vendor/pending";
            }
            return "redirect:/vendor/dashboard";
        } else {
            return "redirect:/";
        }
    }
}
