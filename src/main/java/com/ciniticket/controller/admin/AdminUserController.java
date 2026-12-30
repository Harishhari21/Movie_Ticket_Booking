package com.ciniticket.controller.admin;

import com.ciniticket.entity.User;
import com.ciniticket.service.BookingService;
import com.ciniticket.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private BookingService bookingService;

    @GetMapping
    public String listUsers(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<User> customers = userService.searchCustomers(keyword);
        model.addAttribute("users", customers);
        model.addAttribute("keyword", keyword);
        return "admin/users";
    }

    @PostMapping("/{id}/toggle-block")
    public String toggleBlock(@PathVariable("id") Long userId,
                              @RequestParam("blocked") boolean blocked,
                              RedirectAttributes redirectAttributes) {
        userService.toggleUserBlockStatus(userId, blocked);
        redirectAttributes.addFlashAttribute("successMessage", blocked ? "User has been blocked." : "User has been unblocked.");
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle-active")
    public String toggleActive(@PathVariable("id") Long userId,
                               @RequestParam("active") boolean active,
                               RedirectAttributes redirectAttributes) {
        userService.toggleUserActiveStatus(userId, active);
        redirectAttributes.addFlashAttribute("successMessage", active ? "User activated." : "User deactivated.");
        return "redirect:/admin/users";
    }
}
