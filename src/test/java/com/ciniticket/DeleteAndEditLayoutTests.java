package com.ciniticket;

import com.ciniticket.dto.ScreenDto;
import com.ciniticket.dto.TheatreDto;
import com.ciniticket.entity.Screen;
import com.ciniticket.entity.Seat;
import com.ciniticket.entity.Theatre;
import com.ciniticket.enums.ScreenType;
import com.ciniticket.repository.ScreenRepository;
import com.ciniticket.repository.TheatreRepository;
import com.ciniticket.service.ScreenService;
import com.ciniticket.service.TheatreService;
import jakarta.servlet.ServletContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.ViewResolver;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class DeleteAndEditLayoutTests {
    @Autowired TheatreRepository theatreRepository;
    @Autowired ScreenRepository screenRepository;
    @Autowired TheatreService theatreService;
    @Autowired ScreenService screenService;
    @Autowired ViewResolver viewResolver;
    @Autowired ServletContext servletContext;

    @Test
    void editLayoutDeleteScreenAndDeleteTheatre() throws Exception {
        Theatre base = theatreRepository.findAll().get(0);
        Long vendorId = base.getVendor().getId();

        Theatre theatre = theatreService.addTheatre(vendorId, TheatreDto.builder()
                .theatreName("Delete-Test-Theatre").cityId(base.getCity().getId())
                .addressLine("Test").stateName("Telangana").pincode("500001")
                .contactPhone("9000000000").build());
        Screen screen = screenService.addScreen(vendorId, ScreenDto.builder()
                .theatreId(theatre.getId()).screenName("SAI-4").totalRows(6).totalColumns(8)
                .screenType(ScreenType.IMAX).build());
        assertEquals(48, screenService.getSeatsByScreen(screen.getId()).size());

        // Edit seat numbers/layout: 3 rows x 5 cols, starting row C, starting seat 11 => C11..E15
        Screen updated = screenService.updateScreenLayout(screen.getId(), vendorId, ScreenDto.builder()
                .theatreId(theatre.getId()).screenName("SAI-4").totalRows(3).totalColumns(5)
                .screenType(ScreenType.IMAX).startingRowLabel("C").startingColumnNumber(11).build());
        assertEquals(15, updated.getTotalSeats());
        List<Seat> seats = screenService.getSeatsByScreen(screen.getId());
        assertEquals(15, seats.size());
        assertEquals("C11", seats.get(0).getSeatNumber());
        assertEquals("E15", seats.get(seats.size() - 1).getSeatNumber());

        // Edit template renders
        MockHttpServletRequest req = new MockHttpServletRequest(servletContext);
        MockHttpServletResponse res = new MockHttpServletResponse();
        View view = viewResolver.resolveViewName("vendor/edit-screen", Locale.ENGLISH);
        assertNotNull(view);
        view.render(Map.of("screen", updated, "screenTypes", ScreenType.values(),
                "screenDto", ScreenDto.builder().theatreId(theatre.getId()).screenName("SAI-4")
                        .totalRows(3).totalColumns(5).screenType(ScreenType.IMAX)
                        .startingRowLabel("C").startingColumnNumber(11).build()), req, res);
        assertTrue(res.getContentAsString().contains("Edit Screen"));

        // Delete screen, then delete theatre
        screenService.deleteScreen(screen.getId(), vendorId);
        assertTrue(screenRepository.findById(screen.getId()).isEmpty());
        theatreService.deleteTheatre(theatre.getId(), vendorId);
        assertTrue(theatreRepository.findById(theatre.getId()).isEmpty());
    }
}
