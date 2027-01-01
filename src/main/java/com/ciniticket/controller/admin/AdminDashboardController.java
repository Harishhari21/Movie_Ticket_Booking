package com.ciniticket.controller.admin;

import com.ciniticket.dto.DashboardStatsDto;
import com.ciniticket.entity.SeatCategory;
import com.ciniticket.entity.Show;
import com.ciniticket.entity.ShowSeat;
import com.ciniticket.entity.Vendor;
import com.ciniticket.service.BookingService;
import com.ciniticket.service.ReportService;
import com.ciniticket.service.ShowService;
import com.ciniticket.service.VendorService;
import com.ciniticket.util.PaginationUtil;
import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private VendorService vendorService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ShowService showService;

    @GetMapping("/dashboard")
    public String showAdminDashboard(@RequestParam(value = "showsPage", defaultValue = "0") int showsPage,
                                     @RequestParam(value = "salesPage", defaultValue = "0") int salesPage,
                                     Model model) {
        DashboardStatsDto stats = reportService.getAdminDashboardStats();
        List<Vendor> pendingVendors = vendorService.getPendingVendors();
        Page<Show> shows = PaginationUtil.paginate(showService.getAllShows(), showsPage, 10);

        model.addAttribute("stats", stats);
        model.addAttribute("pendingVendors", pendingVendors);
        model.addAttribute("shows", shows);
        model.addAttribute("seatStatsMap", showService.getShowSeatStatsMap(shows.getContent()));
        model.addAttribute("recentBookings", PaginationUtil.paginate(bookingService.getAllBookings(), salesPage, 10));
        model.addAttribute("showsQuery", PaginationUtil.queryString(java.util.Map.of("salesPage", salesPage)));
        model.addAttribute("salesQuery", PaginationUtil.queryString(java.util.Map.of("showsPage", showsPage)));

        return "admin/dashboard";
    }

    @GetMapping("/shows/{id}/seats")
    public String viewShowSeatsReadOnly(@PathVariable("id") Long showId, Model model) {
        Show show = showService.getShowById(showId);
        List<ShowSeat> showSeats = showService.getShowSeats(showId);

        Map<String, List<ShowSeat>> seatsByRow = showSeats.stream()
                .collect(Collectors.groupingBy(ss -> ss.getSeat().getRowLabel(), LinkedHashMap::new, Collectors.toList()));
        List<SeatCategory> categories = showSeats.stream()
                .map(ss -> ss.getSeat().getCategory())
                .distinct()
                .sorted(Comparator.comparing(SeatCategory::getDisplayOrder))
                .collect(Collectors.toList());

        model.addAttribute("show", show);
        model.addAttribute("seatsByRow", seatsByRow);
        model.addAttribute("categories", categories);
        model.addAttribute("seatStats", showService.computeSeatStats(showSeats));

        return "admin/show-seats";
    }
}
