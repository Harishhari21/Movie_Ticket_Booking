package com.ciniticket;

import com.ciniticket.dto.*;
import com.ciniticket.entity.*;
import com.ciniticket.enums.MovieStatus;
import com.ciniticket.enums.ScreenType;
import com.ciniticket.enums.SeatStatus;
import com.ciniticket.exception.SeatNotAvailableException;
import com.ciniticket.repository.*;
import com.ciniticket.service.ScreenService;
import com.ciniticket.service.SeatLockService;
import com.ciniticket.service.ShowService;
import jakarta.servlet.ServletContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.ViewResolver;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ShowOccupancyAndBlockingTests {

    @Autowired
    private TheatreRepository theatreRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private LanguageRepository languageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ScreenService screenService;

    @Autowired
    private ShowService showService;

    @Autowired
    private SeatLockService seatLockService;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private ViewResolver viewResolver;

    @Autowired
    private ServletContext servletContext;

    @Test
    @DisplayName("Show occupancy counts, vendor per-show seat blocking/unblocking, customer lock rejection, and view rendering")
    void testShowOccupancyAndVendorSeatBlocking() throws Exception {
        Theatre theatre = theatreRepository.findAll().get(0);
        Vendor vendor = theatre.getVendor();
        User anyUser = userRepository.findAll().get(0);

        Movie movie = movieRepository.findAll().stream().findFirst().orElseGet(() -> {
            Language lang = languageRepository.findAll().stream().findFirst()
                    .orElseGet(() -> languageRepository.save(Language.builder().languageName("English").build()));
            return movieRepository.save(Movie.builder()
                    .title("Temp Occupancy Test Movie")
                    .durationMinutes(120)
                    .releaseDate(LocalDate.now())
                    .language(lang)
                    .certificate("UA")
                    .status(MovieStatus.NOW_SHOWING)
                    .build());
        });

        Screen screen = screenService.addScreen(vendor.getId(), ScreenDto.builder()
                .theatreId(theatre.getId())
                .screenName("Occupancy-Test-Screen")
                .totalRows(3)
                .totalColumns(4)
                .screenType(ScreenType.STANDARD_2D)
                .build());

        Show show = showService.scheduleShow(vendor.getId(), ShowDto.builder()
                .theatreId(theatre.getId())
                .screenId(screen.getId())
                .movieId(movie.getId())
                .showDate(LocalDate.now().plusDays(15))
                .startTime(LocalTime.of(18, 0))
                .build());

        List<ShowSeat> showSeats = showService.getShowSeats(show.getId());
        assertEquals(12, showSeats.size());

        // Simulate 1 customer-booked seat
        ShowSeat bookedSeat = showSeats.get(0);
        bookedSeat.setSeatStatus(SeatStatus.BOOKED);
        showSeatRepository.saveAndFlush(bookedSeat);

        // Check stats before blocking
        Map<Long, ShowSeatStatsDto> statsMap = showService.getShowSeatStatsMap(List.of(show));
        ShowSeatStatsDto statsBefore = statsMap.get(show.getId());
        assertNotNull(statsBefore);
        assertEquals(12, statsBefore.getTotalSeats());
        assertEquals(1, statsBefore.getBookedSeats());
        assertEquals(0, statsBefore.getBlockedSeats());
        assertEquals(11, statsBefore.getAvailableSeats());

        // Attempting to block an already booked seat must fail cleanly
        assertThrows(IllegalStateException.class, () ->
                showService.updateShowSeatsBlockStatus(show.getId(), vendor.getId(), List.of(bookedSeat.getId()), true));

        // Block 2 available seats
        List<Long> blockIds = List.of(showSeats.get(1).getId(), showSeats.get(2).getId());
        int blockedCount = showService.updateShowSeatsBlockStatus(show.getId(), vendor.getId(), blockIds, true);
        assertEquals(2, blockedCount);

        ShowSeatStatsDto statsAfterBlock = showService.computeSeatStats(showService.getShowSeats(show.getId()));
        assertEquals(1, statsAfterBlock.getBookedSeats());
        assertEquals(2, statsAfterBlock.getBlockedSeats());
        assertEquals(9, statsAfterBlock.getAvailableSeats());

        // Customer trying to lock a vendor-blocked seat must be rejected
        assertThrows(SeatNotAvailableException.class, () ->
                seatLockService.lockSeats(show.getId(), blockIds, anyUser.getId()));

        // Unblock 1 seat and confirm availability updates
        int unblockedCount = showService.updateShowSeatsBlockStatus(show.getId(), vendor.getId(), List.of(blockIds.get(0)), false);
        assertEquals(1, unblockedCount);

        ShowSeatStatsDto statsAfterUnblock = showService.computeSeatStats(showService.getShowSeats(show.getId()));
        assertEquals(1, statsAfterUnblock.getBlockedSeats());
        assertEquals(10, statsAfterUnblock.getAvailableSeats());

        // Whole-row blocking (Rows A and B): booked seat A1 must be skipped while remaining open seats in A & B are blocked
        ShowService.RowBlockResult rowBlockRes = showService.updateRowSeatsBlockStatus(show.getId(), vendor.getId(), List.of("A", "B"), true);
        assertEquals(1, rowBlockRes.skippedCount(), "Expected already-booked seat A1 to be skipped");
        assertTrue(rowBlockRes.updatedCount() > 0);

        ShowSeatStatsDto statsAfterRowBlock = showService.computeSeatStats(showService.getShowSeats(show.getId()));
        assertEquals(1, statsAfterRowBlock.getBookedSeats());
        assertEquals(7, statsAfterRowBlock.getBlockedSeats()); // 8 seats in A & B minus 1 booked seat A1
        assertEquals(4, statsAfterRowBlock.getAvailableSeats()); // Row C (4 seats) remains available

        // Verify Thymeleaf views render cleanly
        MockHttpServletRequest request = new MockHttpServletRequest(servletContext);

        MockHttpServletResponse dashRes = new MockHttpServletResponse();
        View dashView = viewResolver.resolveViewName("vendor/dashboard", Locale.ENGLISH);
        assertNotNull(dashView);
        dashView.render(Map.of(
                "vendor", vendor,
                "stats", DashboardStatsDto.builder().build(),
                "theatres", List.of(theatre),
                "shows", List.of(show),
                "seatStatsMap", showService.getShowSeatStatsMap(List.of(show)),
                "recentBookings", Collections.emptyList()
        ), request, dashRes);
        assertTrue(dashRes.getContentAsString().contains("Booked"));

        MockHttpServletResponse showsRes = new MockHttpServletResponse();
        View showsView = viewResolver.resolveViewName("vendor/shows", Locale.ENGLISH);
        assertNotNull(showsView);
        showsView.render(Map.of(
                "shows", List.of(show),
                "seatStatsMap", showService.getShowSeatStatsMap(List.of(show)),
                "now", LocalDateTime.now()
        ), request, showsRes);
        assertTrue(showsRes.getContentAsString().contains("Seats / Block"));

        List<ShowSeat> latestSeats = showService.getShowSeats(show.getId());
        Map<String, List<ShowSeat>> seatsByRow = latestSeats.stream()
                .collect(Collectors.groupingBy(ss -> ss.getSeat().getRowLabel(), LinkedHashMap::new, Collectors.toList()));
        List<SeatCategory> cats = latestSeats.stream()
                .map(ss -> ss.getSeat().getCategory())
                .distinct()
                .sorted(Comparator.comparing(SeatCategory::getDisplayOrder))
                .collect(Collectors.toList());

        MockHttpServletResponse showSeatsRes = new MockHttpServletResponse();
        View showSeatsView = viewResolver.resolveViewName("vendor/show-seats", Locale.ENGLISH);
        assertNotNull(showSeatsView);
        showSeatsView.render(Map.of(
                "show", show,
                "seatsByRow", seatsByRow,
                "categories", cats,
                "seatStats", statsAfterRowBlock
        ), request, showSeatsRes);
        String vendorShowSeatsHtml = showSeatsRes.getContentAsString();
        assertTrue(vendorShowSeatsHtml.contains("Seat Block Controls"));
        assertTrue(vendorShowSeatsHtml.contains("Block Selected Rows"));

        // Normal customer sees blocked seats as Sold (seat-booked), NOT as seat-blocked
        MockHttpServletResponse userSeatsRes = new MockHttpServletResponse();
        View userSeatsView = viewResolver.resolveViewName("user/seat-selection", Locale.ENGLISH);
        assertNotNull(userSeatsView);
        userSeatsView.render(Map.of(
                "show", show,
                "seatsByRow", seatsByRow,
                "categories", cats,
                "currentUserId", anyUser.getId(),
                "seatSelectionRequest", new SeatSelectionRequest(),
                "cities", Collections.emptyList()
        ), request, userSeatsRes);
        String userHtml = userSeatsRes.getContentAsString();
        assertTrue(userHtml.contains("seat-booked"));
        assertFalse(userHtml.contains("seat-blocked"));

        // Admin dashboard & read-only seat visualization
        MockHttpServletResponse adminDashRes = new MockHttpServletResponse();
        View adminDashView = viewResolver.resolveViewName("admin/dashboard", Locale.ENGLISH);
        assertNotNull(adminDashView);
        adminDashView.render(Map.of(
                "stats", DashboardStatsDto.builder().build(),
                "pendingVendors", Collections.emptyList(),
                "shows", List.of(show),
                "seatStatsMap", showService.getShowSeatStatsMap(List.of(show)),
                "recentBookings", Collections.emptyList()
        ), request, adminDashRes);
        String adminDashHtml = adminDashRes.getContentAsString();
        assertTrue(adminDashHtml.contains("Scheduled Movies"));
        assertTrue(adminDashHtml.contains("View Seats"));

        MockHttpServletResponse adminSeatsRes = new MockHttpServletResponse();
        View adminSeatsView = viewResolver.resolveViewName("admin/show-seats", Locale.ENGLISH);
        assertNotNull(adminSeatsView);
        adminSeatsView.render(Map.of(
                "show", show,
                "seatsByRow", seatsByRow,
                "categories", cats,
                "seatStats", statsAfterRowBlock
        ), request, adminSeatsRes);
        String adminSeatsHtml = adminSeatsRes.getContentAsString();
        assertTrue(adminSeatsHtml.contains("READ-ONLY SEAT VISUALIZATION"));
        assertFalse(adminSeatsHtml.contains("Block Selected"));
        assertFalse(adminSeatsHtml.contains("seat-blocked"));

        // Finally unblock Rows A & B and verify 11 seats available
        ShowService.RowBlockResult rowUnblockRes = showService.updateRowSeatsBlockStatus(show.getId(), vendor.getId(), List.of("A", "B"), false);
        assertEquals(7, rowUnblockRes.updatedCount());
        assertEquals(11, showService.computeSeatStats(showService.getShowSeats(show.getId())).getAvailableSeats());

        // Verify updating screen tier price/rows syncs unbooked seats on upcoming shows (keeping booked seat price untouched)
        SeatCategory catToUpdate = cats.get(0);
        BigDecimal oldBookedPrice = showSeatRepository.findById(bookedSeat.getId()).orElseThrow().getPrice();
        BigDecimal updatedPrice = new BigDecimal("777.00");
        screenService.saveScreenSeatCategory(screen.getId(), vendor.getId(), SeatCategoryDto.builder()
                .theatreId(theatre.getId())
                .screenId(screen.getId())
                .categoryName(catToUpdate.getCategoryName())
                .defaultPrice(updatedPrice)
                .displayOrder(catToUpdate.getDisplayOrder())
                .colorCode(catToUpdate.getColorCode())
                .build());
        screenService.updateSeatCategoryMappings(screen.getId(), vendor.getId(), Map.of("A", catToUpdate.getId()));

        List<ShowSeat> syncedSeats = showService.getShowSeats(show.getId());
        ShowSeat reloadedBooked = syncedSeats.stream().filter(s -> s.getId().equals(bookedSeat.getId())).findFirst().orElseThrow();
        ShowSeat reloadedAvailRowA = syncedSeats.stream().filter(s -> "A".equals(s.getSeat().getRowLabel()) && s.getSeatStatus() == SeatStatus.AVAILABLE).findFirst().orElseThrow();
        assertEquals(0, oldBookedPrice.compareTo(reloadedBooked.getPrice()), "Booked seat price must stay locked");
        assertEquals(0, updatedPrice.compareTo(reloadedAvailRowA.getPrice()), "Upcoming unbooked seat price must sync to updated screen tier price");
    }
}
