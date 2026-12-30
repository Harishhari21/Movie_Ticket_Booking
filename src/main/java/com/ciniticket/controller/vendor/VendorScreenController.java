package com.ciniticket.controller.vendor;

import com.ciniticket.dto.ScreenDto;
import com.ciniticket.dto.SeatCategoryDto;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.Screen;
import com.ciniticket.entity.Seat;
import com.ciniticket.entity.SeatCategory;
import com.ciniticket.entity.Theatre;
import com.ciniticket.entity.Vendor;
import com.ciniticket.enums.RoleName;
import com.ciniticket.enums.ScreenType;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.ScreenService;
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

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/vendor/screens")
public class VendorScreenController {

    @Autowired
    private ScreenService screenService;

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private VendorService vendorService;

    private Long resolveVendorId(UserSessionDto userSession) {
        if (userSession == null) return null;
        if (userSession.getVendorId() != null) {
            return userSession.getVendorId();
        }
        try {
            Vendor vendor = vendorService.getVendorByUserId(userSession.getUserId());
            if (vendor != null) {
                userSession.setVendorId(vendor.getId());
                return vendor.getId();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private List<Theatre> getAccessibleTheatres(UserSessionDto userSession) {
        Long vendorId = resolveVendorId(userSession);
        if (vendorId != null) {
            return theatreService.getTheatresByVendor(vendorId);
        }
        if (userSession != null && userSession.getRole() == RoleName.ROLE_ADMIN) {
            return theatreService.getAllTheatres();
        }
        return Collections.emptyList();
    }

    @GetMapping
    public String listScreens(@RequestParam(value = "theatreId", required = false) Long theatreId,
                              HttpSession session,
                              Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        List<Theatre> theatres = getAccessibleTheatres(userSession);

        List<Screen> screens = new ArrayList<>();
        if (theatreId != null) {
            screens = screenService.getScreensByTheatre(theatreId);
        } else if (!theatres.isEmpty()) {
            for (Theatre t : theatres) {
                screens.addAll(screenService.getScreensByTheatre(t.getId()));
            }
        }

        model.addAttribute("theatres", theatres);
        model.addAttribute("selectedTheatreId", theatreId);
        model.addAttribute("screens", screens);

        return "vendor/screens";
    }

    @GetMapping("/add")
    public String showAddScreenForm(@RequestParam(value = "theatreId", required = false) Long theatreId,
                                    HttpSession session,
                                    Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        List<Theatre> theatres = getAccessibleTheatres(userSession);

        ScreenDto screenDto = ScreenDto.builder()
                .theatreId(theatreId != null ? theatreId : (!theatres.isEmpty() ? theatres.get(0).getId() : null))
                .totalRows(6)
                .totalColumns(8)
                .screenType(ScreenType.STANDARD_2D)
                .build();

        model.addAttribute("theatres", theatres);
        model.addAttribute("screenDto", screenDto);
        model.addAttribute("screenTypes", ScreenType.values());

        return "vendor/add-screen";
    }

    @PostMapping("/add")
    public String processAddScreen(@Valid @ModelAttribute("screenDto") ScreenDto screenDto,
                                   BindingResult bindingResult,
                                   HttpSession session,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);

        if (bindingResult.hasErrors()) {
            model.addAttribute("theatres", getAccessibleTheatres(userSession));
            model.addAttribute("screenTypes", ScreenType.values());
            return "vendor/add-screen";
        }

        try {
            Screen screen = screenService.addScreen(vendorId, screenDto);
            redirectAttributes.addFlashAttribute("successMessage",
                    String.format("Screen '%s' created with %d automatically generated seats!",
                            screen.getScreenName(), screen.getTotalSeats()));
            return "redirect:/vendor/screens/" + screen.getId() + "/layout";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("theatres", getAccessibleTheatres(userSession));
            model.addAttribute("screenTypes", ScreenType.values());
            return "vendor/add-screen";
        }
    }

    @GetMapping("/{id}/layout")
    public String viewSeatLayout(@PathVariable("id") Long screenId, HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);

        Screen screen = screenService.getScreenById(screenId);
        if (vendorId != null) {
            theatreService.validateTheatreOwnership(screen.getTheatre().getId(), vendorId);
        }

        // Ensure per-screen categories exist before loading seats so migrated colors/prices match
        List<SeatCategory> categories = screenService.getSeatCategoriesByScreen(screenId);
        List<Seat> seats = screenService.getSeatsByScreen(screenId);

        // Group seats by row
        Map<String, List<Seat>> seatsByRow = seats.stream()
                .collect(Collectors.groupingBy(Seat::getRowLabel, LinkedHashMap::new, Collectors.toList()));

        model.addAttribute("screen", screen);
        model.addAttribute("seatsByRow", seatsByRow);
        model.addAttribute("categories", categories);

        return "vendor/seat-layout";
    }

    @GetMapping("/{id}/edit-layout")
    public String showEditLayoutForm(@PathVariable("id") Long screenId, HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (userSession == null) return "redirect:/login?error=session_expired";
        Long vendorId = resolveVendorId(userSession);
        Screen screen = screenService.getScreenById(screenId);
        theatreService.validateTheatreOwnership(screen.getTheatre().getId(), vendorId);
        List<Seat> seats = screenService.getSeatsByScreen(screenId);
        String startRow = seats.isEmpty() ? "A" : seats.get(0).getRowLabel();
        int startCol = seats.stream().mapToInt(Seat::getColumnNumber).min().orElse(1);
        ScreenDto screenDto = ScreenDto.builder()
                .id(screen.getId()).theatreId(screen.getTheatre().getId())
                .screenName(screen.getScreenName()).totalRows(screen.getTotalRows())
                .totalColumns(screen.getTotalColumns()).screenType(screen.getScreenType())
                .startingRowLabel(startRow).startingColumnNumber(startCol).build();
        model.addAttribute("screen", screen);
        model.addAttribute("screenDto", screenDto);
        model.addAttribute("screenTypes", ScreenType.values());
        return "vendor/edit-screen";
    }

    @PostMapping("/{id}/edit-layout")
    public String processEditLayout(@PathVariable("id") Long screenId,
                                    @Valid @ModelAttribute("screenDto") ScreenDto screenDto,
                                    BindingResult bindingResult, HttpSession session, Model model,
                                    RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (userSession == null) return "redirect:/login?error=session_expired";
        Long vendorId = resolveVendorId(userSession);
        if (bindingResult.hasErrors()) {
            model.addAttribute("screen", screenService.getScreenById(screenId));
            model.addAttribute("screenTypes", ScreenType.values());
            return "vendor/edit-screen";
        }
        try {
            Screen screen = screenService.updateScreenLayout(screenId, vendorId, screenDto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Screen '" + screen.getScreenName() + "' layout updated: " + screen.getTotalSeats() + " seats.");
            return "redirect:/vendor/screens/" + screenId + "/layout";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("screen", screenService.getScreenById(screenId));
            model.addAttribute("screenTypes", ScreenType.values());
            return "vendor/edit-screen";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteScreen(@PathVariable("id") Long screenId, HttpSession session, RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (userSession == null) return "redirect:/login?error=session_expired";
        Long vendorId = resolveVendorId(userSession);
        Long theatreId = null;
        try {
            Screen screen = screenService.getScreenById(screenId);
            theatreId = screen.getTheatre().getId();
            String name = screen.getScreenName();
            screenService.deleteScreen(screenId, vendorId);
            redirectAttributes.addFlashAttribute("successMessage", "Screen '" + name + "' deleted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return theatreId != null ? "redirect:/vendor/screens?theatreId=" + theatreId : "redirect:/vendor/screens";
    }

    @GetMapping("/{id}/categories")
    public String manageScreenCategories(@PathVariable("id") Long screenId, HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (userSession == null) {
            return "redirect:/login?error=session_expired";
        }
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null && userSession.getRole() != RoleName.ROLE_ADMIN) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        Screen screen = screenService.getScreenById(screenId);
        theatreService.validateTheatreOwnership(screen.getTheatre().getId(), vendorId);

        List<SeatCategory> categories = screenService.getSeatCategoriesByScreen(screenId);
        List<Seat> seats = screenService.getSeatsByScreen(screenId);

        Map<String, SeatCategory> rowCategoryMap = new LinkedHashMap<>();
        Map<String, Integer> rowSeatCounts = new LinkedHashMap<>();
        for (Seat seat : seats) {
            rowCategoryMap.putIfAbsent(seat.getRowLabel(), seat.getCategory());
            rowSeatCounts.merge(seat.getRowLabel(), 1, Integer::sum);
        }

        SeatCategoryDto categoryDto = SeatCategoryDto.builder()
                .theatreId(screen.getTheatre().getId())
                .screenId(screenId)
                .displayOrder(categories.size() + 1)
                .colorCode("#f59e0b")
                .build();

        model.addAttribute("screen", screen);
        model.addAttribute("categories", categories);
        model.addAttribute("rowCategoryMap", rowCategoryMap);
        model.addAttribute("rowSeatCounts", rowSeatCounts);
        model.addAttribute("categoryDto", categoryDto);

        return "vendor/screen-categories";
    }

    @PostMapping("/{id}/categories/add")
    public String saveScreenCategory(@PathVariable("id") Long screenId,
                                     @Valid @ModelAttribute("categoryDto") SeatCategoryDto categoryDto,
                                     BindingResult bindingResult,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (userSession == null) {
            return "redirect:/login?error=session_expired";
        }
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null && userSession.getRole() != RoleName.ROLE_ADMIN) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid tier details. Ensure price is at least ₹10.00.");
            return "redirect:/vendor/screens/" + screenId + "/categories";
        }

        try {
            SeatCategory saved = screenService.saveScreenSeatCategory(screenId, vendorId, categoryDto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Tier '" + saved.getCategoryName() + "' (₹" + saved.getDefaultPrice() + ", Order " + saved.getDisplayOrder() + ") saved for this screen.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/vendor/screens/" + screenId + "/categories";
    }

    @PostMapping("/{id}/categories/{catId}/delete")
    public String deleteScreenCategory(@PathVariable("id") Long screenId,
                                       @PathVariable("catId") Long catId,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (userSession == null) {
            return "redirect:/login?error=session_expired";
        }
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null && userSession.getRole() != RoleName.ROLE_ADMIN) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        try {
            screenService.deleteScreenSeatCategory(screenId, catId, vendorId);
            redirectAttributes.addFlashAttribute("successMessage", "Screen tier deleted.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/vendor/screens/" + screenId + "/categories";
    }

    @PostMapping("/{id}/categories/assign-rows")
    public String assignScreenRows(@PathVariable("id") Long screenId,
                                   @RequestParam Map<String, String> params,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (userSession == null) {
            return "redirect:/login?error=session_expired";
        }
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null && userSession.getRole() != RoleName.ROLE_ADMIN) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        Map<String, Long> rowMapping = new LinkedHashMap<>();
        params.forEach((key, value) -> {
            if (key.startsWith("row_") && value != null && !value.isBlank()) {
                rowMapping.put(key.substring(4), Long.valueOf(value));
            }
        });

        try {
            screenService.updateSeatCategoryMappings(screenId, vendorId, rowMapping);
            redirectAttributes.addFlashAttribute("successMessage", "Row categories, colors, and prices updated for this screen.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/vendor/screens/" + screenId + "/categories";
    }

    @PostMapping("/{id}/categories/auto-distribute")
    public String autoDistributeRows(@PathVariable("id") Long screenId,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (userSession == null) {
            return "redirect:/login?error=session_expired";
        }
        Long vendorId = resolveVendorId(userSession);
        if (vendorId == null && userSession.getRole() != RoleName.ROLE_ADMIN) {
            session.invalidate();
            return "redirect:/login?error=session_expired";
        }

        try {
            screenService.autoDistributeRowCategories(screenId, vendorId);
            redirectAttributes.addFlashAttribute("successMessage", "All rows on this screen were automatically distributed by Display Order (Order 1 at Row A → highest at back).");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/vendor/screens/" + screenId + "/categories";
    }
}
