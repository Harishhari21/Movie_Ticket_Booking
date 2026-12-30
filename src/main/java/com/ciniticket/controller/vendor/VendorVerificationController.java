package com.ciniticket.controller.vendor;

import com.ciniticket.dto.TicketVerificationResponse;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.User;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.TicketService;
import com.ciniticket.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/vendor/verify")
public class VendorVerificationController {

    @Autowired
    private TicketService ticketService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String showVerificationPage() {
        return "vendor/verify-ticket";
    }

    @PostMapping
    public String verifyTicket(@RequestParam("identifier") String identifier,
                               HttpSession session,
                               Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        User verifier = userService.getUserById(userSession.getUserId());

        TicketVerificationResponse result = ticketService.verifyTicket(identifier, verifier);

        model.addAttribute("result", result);
        model.addAttribute("searchedIdentifier", identifier);

        return "vendor/verify-ticket";
    }
}
