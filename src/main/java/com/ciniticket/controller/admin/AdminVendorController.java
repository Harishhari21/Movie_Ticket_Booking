package com.ciniticket.controller.admin;

import com.ciniticket.dto.ScreenDto;
import com.ciniticket.entity.Screen;
import com.ciniticket.entity.Seat;
import com.ciniticket.entity.Vendor;
import com.ciniticket.enums.ScreenType;
import com.ciniticket.service.ScreenService;
import com.ciniticket.enums.VendorStatus;
import com.ciniticket.service.BookingService;
import com.ciniticket.service.ReportService;
import com.ciniticket.service.TheatreService;
import com.ciniticket.service.VendorService;
import com.ciniticket.util.PaginationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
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

    @Autowired
    private ScreenService screenService;

    @GetMapping
    public String listVendors(@RequestParam(value = "keyword", required = false) String keyword,
                              @RequestParam(value = "page", defaultValue = "0") int page, Model model) {
        model.addAttribute("vendors", PaginationUtil.paginate(vendorService.searchVendors(keyword), page, 20));
        model.addAttribute("keyword", keyword);
        model.addAttribute("paginationQuery", PaginationUtil.queryString(java.util.Map.of("keyword", keyword != null ? keyword : "")));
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

    @PostMapping("/{vendorId}/theatres/{theatreId}/delete")
    public String deleteTheatre(@PathVariable Long vendorId, @PathVariable Long theatreId, RedirectAttributes redirectAttributes) {
        try {
            String name = theatreService.getTheatreById(theatreId).getTheatreName();
            theatreService.deleteTheatre(theatreId, null); // admin bypasses ownership
            redirectAttributes.addFlashAttribute("successMessage", "Theatre '" + name + "' deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/vendors/" + vendorId;
    }

    @PostMapping("/{vendorId}/screens/{screenId}/delete")
    public String deleteScreen(@PathVariable Long vendorId, @PathVariable Long screenId, RedirectAttributes redirectAttributes) {
        try {
            String name = screenService.getScreenById(screenId).getScreenName();
            screenService.deleteScreen(screenId, null);
            redirectAttributes.addFlashAttribute("successMessage", "Screen '" + name + "' deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/vendors/" + vendorId;
    }

    @GetMapping("/{vendorId}/screens/{screenId}/edit-layout")
    public String showEditLayout(@PathVariable Long vendorId, @PathVariable Long screenId, Model model) {
        Screen screen = screenService.getScreenById(screenId);
        List<Seat> seats = screenService.getSeatsByScreen(screenId);
        ScreenDto dto = ScreenDto.builder().id(screen.getId()).theatreId(screen.getTheatre().getId())
                .screenName(screen.getScreenName()).totalRows(screen.getTotalRows())
                .totalColumns(screen.getTotalColumns()).screenType(screen.getScreenType())
                .startingRowLabel(seats.isEmpty() ? "A" : seats.get(0).getRowLabel())
                .startingColumnNumber(seats.stream().mapToInt(Seat::getColumnNumber).min().orElse(1)).build();
        model.addAttribute("screen", screen);
        model.addAttribute("screenDto", dto);
        model.addAttribute("screenTypes", ScreenType.values());
        model.addAttribute("formAction", "/admin/vendors/" + vendorId + "/screens/" + screenId + "/edit-layout");
        model.addAttribute("backUrl", "/admin/vendors/" + vendorId);
        return "vendor/edit-screen";
    }

    @PostMapping("/{vendorId}/screens/{screenId}/edit-layout")
    public String processEditLayout(@PathVariable Long vendorId, @PathVariable Long screenId,
                                    @Valid @ModelAttribute("screenDto") ScreenDto dto, BindingResult bindingResult,
                                    Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("screen", screenService.getScreenById(screenId));
            model.addAttribute("screenTypes", ScreenType.values());
            model.addAttribute("formAction", "/admin/vendors/" + vendorId + "/screens/" + screenId + "/edit-layout");
            model.addAttribute("backUrl", "/admin/vendors/" + vendorId);
            return "vendor/edit-screen";
        }
        try {
            Screen screen = screenService.updateScreenLayout(screenId, null, dto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Screen '" + screen.getScreenName() + "' layout updated: " + screen.getTotalSeats() + " seats.");
            return "redirect:/admin/vendors/" + vendorId;
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("screen", screenService.getScreenById(screenId));
            model.addAttribute("screenTypes", ScreenType.values());
            model.addAttribute("formAction", "/admin/vendors/" + vendorId + "/screens/" + screenId + "/edit-layout");
            model.addAttribute("backUrl", "/admin/vendors/" + vendorId);
            return "vendor/edit-screen";
        }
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
