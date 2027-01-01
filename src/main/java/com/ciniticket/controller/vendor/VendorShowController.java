package com.ciniticket.controller.vendor;

import com.ciniticket.dto.ShowDto;
import com.ciniticket.dto.ShowSeatStatsDto;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.Movie;
import com.ciniticket.entity.Screen;
import com.ciniticket.entity.SeatCategory;
import com.ciniticket.entity.Show;
import com.ciniticket.entity.ShowSeat;
import com.ciniticket.entity.Theatre;
import com.ciniticket.entity.Vendor;
import com.ciniticket.enums.MovieStatus;
import com.ciniticket.enums.RoleName;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.MovieService;
import com.ciniticket.service.ScreenService;
import com.ciniticket.service.ShowService;
import com.ciniticket.service.TheatreService;
import com.ciniticket.service.VendorService;
import com.ciniticket.util.PaginationUtil;
import org.springframework.data.domain.Page;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/vendor/shows")
public class VendorShowController {

    @Autowired
    private ShowService showService;

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private ScreenService screenService;

    @Autowired
    private MovieService movieService;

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
    public String listShows(@RequestParam(value = "page", defaultValue = "0") int page,
                            HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        List<Show> allShows = (vendorId != null) ? showService.getShowsByVendor(vendorId) : Collections.emptyList();
        Page<Show> shows = PaginationUtil.paginate(allShows, page, 20);
        model.addAttribute("shows", shows);
        model.addAttribute("seatStatsMap", showService.getShowSeatStatsMap(shows.getContent()));
        model.addAttribute("now", LocalDateTime.now());
        return "vendor/shows";
    }

    @PostMapping("/cancel/{id}")
    public String cancelShow(@PathVariable("id") Long showId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        try {
            showService.cancelShow(showId, vendorId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Show cancelled successfully. All booked tickets have been cancelled and refunded.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/vendor/shows";
    }

    @GetMapping("/screens-by-theatre")
    @ResponseBody
    public List<Map<String, Object>> getScreensByTheatre(@RequestParam("theatreId") Long theatreId) {
        List<Screen> screens = screenService.getScreensByTheatre(theatreId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Screen s : screens) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", s.getId());
            map.put("screenName", s.getScreenName());
            map.put("screenType", s.getScreenType() != null ? s.getScreenType().getDisplayName() : "2D");
            map.put("totalSeats", s.getTotalSeats());
            result.add(map);
        }
        return result;
    }

    private List<Movie> getSchedulableMovies() {
        return movieService.getAllMovies().stream()
                .filter(m -> m.getStatus() != MovieStatus.INACTIVE)
                .toList();
    }

    @GetMapping("/add")
    public String showAddShowForm(@RequestParam(value = "theatreId", required = false) Long theatreId,
                                  HttpSession session,
                                  Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        List<Theatre> theatres = getAccessibleTheatres(userSession);
        List<Movie> activeMovies = getSchedulableMovies();

        List<Screen> screens = new ArrayList<>();
        Long selectedTheatreId = (theatreId != null) ? theatreId : (!theatres.isEmpty() ? theatres.get(0).getId() : null);
        if (selectedTheatreId != null) {
            screens = screenService.getScreensByTheatre(selectedTheatreId);
        }

        ShowDto showDto = ShowDto.builder()
                .theatreId(selectedTheatreId)
                .showDate(LocalDate.now())
                .startTime(LocalTime.of(10, 0))
                .build();

        model.addAttribute("theatres", theatres);
        model.addAttribute("screens", screens);
        model.addAttribute("movies", activeMovies);
        model.addAttribute("showDto", showDto);

        return "vendor/add-show";
    }

    @PostMapping("/add")
    public String processAddShow(@Valid @ModelAttribute("showDto") ShowDto showDto,
                                 BindingResult bindingResult,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);

        if (bindingResult.hasErrors()) {
            populateFormDependencies(userSession, showDto.getTheatreId(), model);
            return "vendor/add-show";
        }

        try {
            Show show = showService.scheduleShow(vendorId, showDto);
            redirectAttributes.addFlashAttribute("successMessage",
                    String.format("Show scheduled for '%s' at %s (%s) on %s!",
                            show.getMovie().getTitle(),
                            show.getScreen().getScreenName(),
                            show.getStartTime().toLocalTime(),
                            show.getShowDate()));
            return "redirect:/vendor/shows";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormDependencies(userSession, showDto.getTheatreId(), model);
            return "vendor/add-show";
        }
    }

    private void populateFormDependencies(UserSessionDto userSession, Long theatreId, Model model) {
        List<Theatre> theatres = getAccessibleTheatres(userSession);
        List<Movie> activeMovies = getSchedulableMovies();
        List<Screen> screens = (theatreId != null) ? screenService.getScreensByTheatre(theatreId) : new ArrayList<>();

        model.addAttribute("theatres", theatres);
        model.addAttribute("screens", screens);
        model.addAttribute("movies", activeMovies);
    }

    @GetMapping("/{id}/seats")
    public String viewShowSeats(@PathVariable("id") Long showId, HttpSession session, Model model) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);

        Show show = showService.getShowById(showId);
        theatreService.validateTheatreOwnership(show.getTheatre().getId(), vendorId);

        List<ShowSeat> showSeats = showService.getShowSeats(showId);
        Map<String, List<ShowSeat>> seatsByRow = showSeats.stream()
                .collect(Collectors.groupingBy(ss -> ss.getSeat().getRowLabel(), LinkedHashMap::new, Collectors.toList()));
        List<SeatCategory> categories = showSeats.stream()
                .map(ss -> ss.getSeat().getCategory())
                .distinct()
                .sorted(Comparator.comparing(SeatCategory::getDisplayOrder))
                .collect(Collectors.toList());
        ShowSeatStatsDto seatStats = showService.computeSeatStats(showSeats);

        model.addAttribute("show", show);
        model.addAttribute("seatsByRow", seatsByRow);
        model.addAttribute("categories", categories);
        model.addAttribute("seatStats", seatStats);
        return "vendor/show-seats";
    }

    @PostMapping("/{id}/seats/block")
    public String blockShowSeats(@PathVariable("id") Long showId,
                                 @RequestParam(value = "showSeatIds", required = false) List<Long> showSeatIds,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        return handleSeatBlockUpdate(showId, showSeatIds, true, session, redirectAttributes);
    }

    @PostMapping("/{id}/seats/unblock")
    public String unblockShowSeats(@PathVariable("id") Long showId,
                                   @RequestParam(value = "showSeatIds", required = false) List<Long> showSeatIds,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        return handleSeatBlockUpdate(showId, showSeatIds, false, session, redirectAttributes);
    }

    @PostMapping("/{id}/seats/block-rows")
    public String blockShowRows(@PathVariable("id") Long showId,
                                @RequestParam(value = "rowLabels", required = false) List<String> rowLabels,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        return handleRowBlockUpdate(showId, rowLabels, true, session, redirectAttributes);
    }

    @PostMapping("/{id}/seats/unblock-rows")
    public String unblockShowRows(@PathVariable("id") Long showId,
                                  @RequestParam(value = "rowLabels", required = false) List<String> rowLabels,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        return handleRowBlockUpdate(showId, rowLabels, false, session, redirectAttributes);
    }

    private String handleSeatBlockUpdate(Long showId,
                                         List<Long> showSeatIds,
                                         boolean block,
                                         HttpSession session,
                                         RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        try {
            int updated = showService.updateShowSeatsBlockStatus(showId, vendorId, showSeatIds, block);
            String verb = block ? "blocked" : "unblocked";
            redirectAttributes.addFlashAttribute("successMessage",
                    updated + " seat(s) " + verb + " successfully for this show.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/vendor/shows/" + showId + "/seats";
    }

    private String handleRowBlockUpdate(Long showId,
                                        List<String> rowLabels,
                                        boolean block,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        UserSessionDto userSession = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        Long vendorId = resolveVendorId(userSession);
        try {
            ShowService.RowBlockResult result = showService.updateRowSeatsBlockStatus(showId, vendorId, rowLabels, block);
            String rowsStr = (rowLabels != null) ? String.join(", ", rowLabels) : "";
            if (block) {
                String msg = "Blocked " + result.updatedCount() + " available seat(s) in row(s) " + rowsStr + ".";
                if (result.skippedCount() > 0) {
                    msg += " (" + result.skippedCount() + " already booked/held seat(s) kept untouched.)";
                }
                redirectAttributes.addFlashAttribute("successMessage", msg);
            } else {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Unblocked " + result.updatedCount() + " seat(s) in row(s) " + rowsStr + ".");
            }
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/vendor/shows/" + showId + "/seats";
    }
}
