package com.ciniticket.controller.vendor;

import com.ciniticket.dto.SeatCategoryDto;
import com.ciniticket.dto.TheatreDto;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.City;
import com.ciniticket.entity.SeatCategory;
import com.ciniticket.entity.Theatre;
import com.ciniticket.entity.Vendor;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.CityService;
import com.ciniticket.service.TheatreService;
import com.ciniticket.service.VendorService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/vendor/theatres")
public class VendorTheatreController {

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private CityService cityService;

    @Autowired
    private VendorService vendorService;

    private Long resolveVendorId(UserSessionDto userSession) {
        if (userSession == null) return null;
        try {
            // First check if cached vendorId exists in DB
            if (userSession.getVendorId() != null) {
                try {
                    Vendor v = vendorService.getVendorById(userSession.getVendorId());
                    if (v != null) return v.getId();
                } catch (Exception ignored) {
                }
            }
            // Fallback: look up by userId
            if (userSession.getUserId() != null) {
                Vendor v = vendorService.getVendorByUserId(userSession.getUserId());
                if (v != null) {
                    userSession.setVendorId(v.getId());
                    return v.getId();
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    @GetMapping
    public String listTheatres(@org.springframework.web.bind.annotation.RequestParam(value = "page", defaultValue = "0") int page,
                               HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        model.addAttribute("theatres", com.ciniticket.util.PaginationUtil.paginate(
                theatreService.getTheatresByVendor(vendorId), page, 12));
        return "vendor/theatres";
    }

    @GetMapping("/add")
    public String showAddTheatreForm(HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        List<City> cities = cityService.getAllActiveCities();
        model.addAttribute("cities", cities);
        model.addAttribute("theatreDto", new TheatreDto());
        return "vendor/add-theatre";
    }

    @PostMapping("/add")
    public String processAddTheatre(@Valid @ModelAttribute("theatreDto") TheatreDto theatreDto,
                                    BindingResult bindingResult,
                                    HttpSession session,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("cities", cityService.getAllActiveCities());
            return "vendor/add-theatre";
        }

        try {
            Theatre theatre = theatreService.addTheatre(vendorId, theatreDto);
            redirectAttributes.addFlashAttribute("successMessage", "Theatre '" + theatre.getTheatreName() + "' added successfully with default seat categories.");
            return "redirect:/vendor/theatres";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("cities", cityService.getAllActiveCities());
            return "vendor/add-theatre";
        }
    }

    @GetMapping("/{id}/categories")
    public String manageCategories(@PathVariable("id") Long theatreId, HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        theatreService.validateTheatreOwnership(theatreId, vendorId);

        Theatre theatre = theatreService.getTheatreById(theatreId);
        List<SeatCategory> categories = theatreService.getSeatCategoriesByTheatre(theatreId);

        SeatCategoryDto categoryDto = SeatCategoryDto.builder()
                .theatreId(theatreId)
                .build();

        model.addAttribute("theatre", theatre);
        model.addAttribute("categories", categories);
        model.addAttribute("categoryDto", categoryDto);

        return "vendor/categories";
    }

    @PostMapping("/categories/add")
    public String addCategory(@Valid @ModelAttribute("categoryDto") SeatCategoryDto categoryDto,
                              BindingResult bindingResult,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid category details.");
            return "redirect:/vendor/theatres/" + categoryDto.getTheatreId() + "/categories";
        }

        try {
            SeatCategory saved = theatreService.addSeatCategory(vendorId, categoryDto);
            redirectAttributes.addFlashAttribute("successMessage", "Tier '" + saved.getCategoryName() + "' (₹" + saved.getDefaultPrice() + ") configured successfully with color " + saved.getColorCode() + ".");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/vendor/theatres/" + categoryDto.getTheatreId() + "/categories";
    }

    @PostMapping("/categories/{catId}/delete")
    public String deleteCategory(@PathVariable("catId") Long catId,
                                 @RequestParam("theatreId") Long theatreId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        try {
            theatreService.deleteSeatCategory(catId, vendorId);
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete category: " + ex.getMessage());
        }

        return "redirect:/vendor/theatres/" + theatreId + "/categories";
    }

    @PostMapping("/{id}/delete")
    public String deleteTheatre(@PathVariable("id") Long theatreId, HttpSession session, RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }
        try {
            String name = theatreService.getTheatreById(theatreId).getTheatreName();
            theatreService.deleteTheatre(theatreId, vendorId);
            redirectAttributes.addFlashAttribute("successMessage", "Theatre '" + name + "' deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/vendor/theatres";
    }

    @PostMapping("/{id}/toggle-status")
    public String toggleStatus(@PathVariable("id") Long theatreId, HttpSession session, RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        try {
            theatreService.toggleTheatreStatus(theatreId, vendorId);
            redirectAttributes.addFlashAttribute("successMessage", "Theatre status updated.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/vendor/theatres";
    }
}
