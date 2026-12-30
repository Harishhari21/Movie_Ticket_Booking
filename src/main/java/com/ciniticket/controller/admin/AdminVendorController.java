package com.ciniticket.controller.admin;

import com.ciniticket.entity.Vendor;
import com.ciniticket.enums.VendorStatus;
import com.ciniticket.service.BookingService;
import com.ciniticket.service.ReportService;
import com.ciniticket.service.TheatreService;
import com.ciniticket.service.VendorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/vendors")
public class AdminVendorController {

    @Autowired
    private VendorService vendorService;

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ReportService reportService;

    @GetMapping
    public String listVendors(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Vendor> vendors = vendorService.searchVendors(keyword);
        model.addAttribute("vendors", vendors);
        model.addAttribute("keyword", keyword);
        return "admin/vendors";
    }

    @GetMapping("/{id}")
    public String viewVendorDetails(@PathVariable("id") Long vendorId, Model model) {
        Vendor vendor = vendorService.getVendorById(vendorId);
        model.addAttribute("vendor", vendor);
        model.addAttribute("theatres", theatreService.getTheatresByVendor(vendorId));
        model.addAttribute("bookings", bookingService.getVendorBookings(vendorId));
        model.addAttribute("stats", reportService.getVendorDashboardStats(vendorId));
        return "admin/vendor-details";
    }

    @PostMapping("/{id}/approve")
    public String approveVendor(@PathVariable("id") Long vendorId,
                                @RequestParam(value = "remarks", required = false) String remarks,
                                RedirectAttributes redirectAttributes) {
        vendorService.updateVendorStatus(vendorId, VendorStatus.APPROVED, remarks);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor approved successfully! The vendor can now login and manage theatres.");
        return "redirect:/admin/vendors/" + vendorId;
    }

    @PostMapping("/{id}/reject")
    public String rejectVendor(@PathVariable("id") Long vendorId,
                               @RequestParam("remarks") String remarks,
                               RedirectAttributes redirectAttributes) {
        vendorService.updateVendorStatus(vendorId, VendorStatus.REJECTED, remarks);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor application rejected.");
        return "redirect:/admin/vendors/" + vendorId;
    }

    @PostMapping("/{id}/block")
    public String blockVendor(@PathVariable("id") Long vendorId,
                              @RequestParam(value = "remarks", required = false) String remarks,
                              RedirectAttributes redirectAttributes) {
        vendorService.updateVendorStatus(vendorId, VendorStatus.BLOCKED, remarks);
        redirectAttributes.addFlashAttribute("successMessage", "Vendor account suspended/blocked.");
        return "redirect:/admin/vendors/" + vendorId;
    }

    @PostMapping("/{id}/activate")
    public String activateVendor(@PathVariable("id") Long vendorId, RedirectAttributes redirectAttributes) {
        vendorService.updateVendorStatus(vendorId, VendorStatus.APPROVED, "Account reactivated by admin.");
        redirectAttributes.addFlashAttribute("successMessage", "Vendor account activated.");
        return "redirect:/admin/vendors/" + vendorId;
    }
}
