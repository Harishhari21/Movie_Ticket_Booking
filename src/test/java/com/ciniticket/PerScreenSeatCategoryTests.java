package com.ciniticket;

import com.ciniticket.dto.ScreenDto;
import com.ciniticket.dto.SeatCategoryDto;
import com.ciniticket.entity.Screen;
import com.ciniticket.entity.Seat;
import com.ciniticket.entity.SeatCategory;
import com.ciniticket.entity.Theatre;
import com.ciniticket.enums.ScreenType;
import com.ciniticket.repository.TheatreRepository;
import com.ciniticket.service.ScreenService;
import com.ciniticket.service.TheatreService;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PerScreenSeatCategoryTests {

    @Autowired
    private TheatreRepository theatreRepository;

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private ScreenService screenService;

    @Autowired
    private ViewResolver viewResolver;

    @Autowired
    private ServletContext servletContext;

    @Test
    @DisplayName("Each screen maintains independent seat categories, colors, prices, display order, and row mappings")
    void testIndependentPerScreenCategoriesAndRows() throws Exception {
        List<Theatre> theatres = theatreRepository.findAll();
        assertFalse(theatres.isEmpty(), "Expected at least one theatre in DB for integration test");

        Theatre theatre = theatres.get(0);
        Long vendorId = theatre.getVendor().getId();

        // Create two fresh screens inside the same theatre (rolled back after test)
        Screen screen1 = screenService.addScreen(vendorId, ScreenDto.builder()
                .theatreId(theatre.getId())
                .screenName("Test-Screen-Alpha")
                .totalRows(4)
                .totalColumns(6)
                .screenType(ScreenType.IMAX)
                .build());

        Screen screen2 = screenService.addScreen(vendorId, ScreenDto.builder()
                .theatreId(theatre.getId())
                .screenName("Test-Screen-Beta")
                .totalRows(4)
                .totalColumns(6)
                .screenType(ScreenType.STANDARD_2D)
                .build());

        List<SeatCategory> s1Cats = screenService.getSeatCategoriesByScreen(screen1.getId());
        List<SeatCategory> s2Cats = screenService.getSeatCategoriesByScreen(screen2.getId());
        List<SeatCategory> theatreDefaults = theatreService.getSeatCategoriesByTheatre(theatre.getId());

        assertFalse(s1Cats.isEmpty());
        assertEquals(s1Cats.size(), s2Cats.size());

        // Customize "Gold" ONLY on Screen 1 with unique color, price, and displayOrder=1
        screenService.saveScreenSeatCategory(screen1.getId(), vendorId, SeatCategoryDto.builder()
                .theatreId(theatre.getId())
                .screenId(screen1.getId())
                .categoryName("Gold")
                .defaultPrice(new BigDecimal("499.00"))
                .displayOrder(1)
                .colorCode("#123456")
                .build());

        SeatCategory s1Gold = screenService.getSeatCategoriesByScreen(screen1.getId()).stream()
                .filter(c -> c.getCategoryName().equalsIgnoreCase("Gold"))
                .findFirst().orElseThrow();
        SeatCategory s2Gold = screenService.getSeatCategoriesByScreen(screen2.getId()).stream()
                .filter(c -> c.getCategoryName().equalsIgnoreCase("Gold"))
                .findFirst().orElseThrow();
        SeatCategory tplGold = theatreService.getSeatCategoriesByTheatre(theatre.getId()).stream()
                .filter(c -> c.getCategoryName().equalsIgnoreCase("Gold"))
                .findFirst().orElseThrow();

        assertEquals(0, new BigDecimal("499.00").compareTo(s1Gold.getDefaultPrice()));
        assertEquals("#123456", s1Gold.getColorCode());
        assertNotEquals("#123456", s2Gold.getColorCode());
        assertNotEquals(0, s1Gold.getDefaultPrice().compareTo(s2Gold.getDefaultPrice()));
        assertNotEquals(0, s1Gold.getDefaultPrice().compareTo(tplGold.getDefaultPrice()));

        // Theatre defaults count must remain unchanged (no pollution from per-screen copies)
        assertEquals(theatreDefaults.size(), theatreService.getSeatCategoriesByTheatre(theatre.getId()).size());

        // Auto-distribute rows on Screen 1: lowest displayOrder (Gold = 1) must be assigned to Row A
        screenService.autoDistributeRowCategories(screen1.getId(), vendorId);
        List<Seat> s1Seats = screenService.getSeatsByScreen(screen1.getId());
        Seat rowASeat = s1Seats.stream().filter(s -> "A".equals(s.getRowLabel())).findFirst().orElseThrow();
        assertEquals(s1Gold.getId(), rowASeat.getCategory().getId());

        // Manual row mapping: move Row A to another tier and verify deleting an assigned tier is blocked
        SeatCategory otherTier = s1Cats.stream()
                .filter(c -> !c.getId().equals(s1Gold.getId()))
                .findFirst().orElseThrow();
        screenService.updateSeatCategoryMappings(screen1.getId(), vendorId, Map.of("A", otherTier.getId()));

        assertThrows(IllegalStateException.class, () ->
                screenService.deleteScreenSeatCategory(screen1.getId(), otherTier.getId(), vendorId));

        // Add an unassigned custom tier and delete it cleanly
        SeatCategory custom = screenService.saveScreenSeatCategory(screen1.getId(), vendorId, SeatCategoryDto.builder()
                .theatreId(theatre.getId())
                .screenId(screen1.getId())
                .categoryName("Couple Box")
                .defaultPrice(new BigDecimal("850.00"))
                .displayOrder(99)
                .colorCode("#ec4899")
                .build());
        assertDoesNotThrow(() -> screenService.deleteScreenSeatCategory(screen1.getId(), custom.getId(), vendorId));

        // Verify Thymeleaf templates render cleanly without SpEL/template errors
        Map<String, SeatCategory> rowCategoryMap = new LinkedHashMap<>();
        Map<String, Integer> rowSeatCounts = new LinkedHashMap<>();
        for (Seat seat : s1Seats) {
            rowCategoryMap.putIfAbsent(seat.getRowLabel(), seat.getCategory());
            rowSeatCounts.merge(seat.getRowLabel(), 1, Integer::sum);
        }

        MockHttpServletRequest request = new MockHttpServletRequest(servletContext);
        MockHttpServletResponse response1 = new MockHttpServletResponse();
        View screenCatView = viewResolver.resolveViewName("vendor/screen-categories", Locale.ENGLISH);
        assertNotNull(screenCatView);
        screenCatView.render(Map.of(
                "screen", screen1,
                "categories", screenService.getSeatCategoriesByScreen(screen1.getId()),
                "rowCategoryMap", rowCategoryMap,
                "rowSeatCounts", rowSeatCounts,
                "categoryDto", SeatCategoryDto.builder()
                        .theatreId(theatre.getId())
                        .screenId(screen1.getId())
                        .displayOrder(5)
                        .colorCode("#123456")
                        .build()
        ), request, response1);
        String renderedScreenCats = response1.getContentAsString();
        assertTrue(renderedScreenCats.contains("Screen Tiers, Colors &amp; Row Pricing")
                || renderedScreenCats.contains("Screen Tiers, Colors & Row Pricing"));
        assertTrue(renderedScreenCats.contains("Row Tier Assignment"));
        assertTrue(renderedScreenCats.contains("rangeAssignForm"));

        MockHttpServletResponse response2 = new MockHttpServletResponse();
        View layoutView = viewResolver.resolveViewName("vendor/seat-layout", Locale.ENGLISH);
        assertNotNull(layoutView);
        layoutView.render(Map.of(
                "screen", screen1,
                "seatsByRow", s1Seats.stream()
                        .collect(Collectors.groupingBy(Seat::getRowLabel, LinkedHashMap::new, Collectors.toList())),
                "categories", screenService.getSeatCategoriesByScreen(screen1.getId())
        ), request, response2);
        assertTrue(response2.getContentAsString().contains("Edit Colors, Prices"));

        MockHttpServletResponse response3 = new MockHttpServletResponse();
        View theatresView = viewResolver.resolveViewName("vendor/theatres", Locale.ENGLISH);
        assertNotNull(theatresView);
        Theatre freshTheatre = theatreRepository.findById(theatre.getId()).orElseThrow();
        theatresView.render(Map.of("theatres", List.of(freshTheatre)), request, response3);
        String renderedTheatres = response3.getContentAsString();
        assertTrue(renderedTheatres.contains("Default Tiers:"));
        assertFalse(renderedTheatres.contains("/categories"));

        // Verify 50-row screen (A..Z, AA..AX) and 10-column aisle class generation
        Screen largeScreen = screenService.addScreen(vendorId, ScreenDto.builder()
                .theatreId(theatre.getId())
                .screenName("Mega-50-Row-Screen")
                .totalRows(50)
                .totalColumns(25)
                .screenType(ScreenType.IMAX)
                .build());
        assertEquals(1250, largeScreen.getTotalSeats());
        List<Seat> largeSeats = screenService.getSeatsByScreen(largeScreen.getId());
        List<String> distinctRows = largeSeats.stream().map(Seat::getRowLabel).distinct().toList();
        assertEquals(50, distinctRows.size());
        assertEquals("A", distinctRows.get(0));
        assertEquals("Z", distinctRows.get(25));
        assertEquals("AA", distinctRows.get(26));
        assertEquals("AX", distinctRows.get(49));

        MockHttpServletResponse largeLayoutRes = new MockHttpServletResponse();
        layoutView.render(Map.of(
                "screen", largeScreen,
                "seatsByRow", largeSeats.stream()
                        .collect(Collectors.groupingBy(Seat::getRowLabel, LinkedHashMap::new, Collectors.toList())),
                "categories", screenService.getSeatCategoriesByScreen(largeScreen.getId())
        ), request, largeLayoutRes);
        assertTrue(largeLayoutRes.getContentAsString().contains("seat-aisle-after"));
    }
}
