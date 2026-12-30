package com.ciniticket;

import com.ciniticket.dto.ScreenDto;
import com.ciniticket.dto.ShowDto;
import com.ciniticket.entity.Screen;
import com.ciniticket.entity.Seat;
import com.ciniticket.entity.Show;
import com.ciniticket.enums.ScreenType;
import com.ciniticket.exception.ShowConflictException;
import com.ciniticket.service.ScreenService;
import com.ciniticket.service.ShowService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ShowOverlapAndSeatGenerationTests {

    @Autowired
    private ScreenService screenService;

    @Autowired
    private ShowService showService;

    @Test
    @DisplayName("Should automatically generate physical seats A1..H10 for 8 rows by 10 columns screen")
    void testAutomaticSeatMatrixGeneration() {
        ScreenDto dto = ScreenDto.builder()
                .theatreId(1L)
                .screenName("Test Audi Max")
                .totalRows(8)
                .totalColumns(10)
                .screenType(ScreenType.IMAX)
                .build();

        Screen screen = screenService.addScreen(1L, dto);

        assertNotNull(screen.getId());
        assertEquals(80, screen.getTotalSeats());

        List<Seat> seats = screenService.getSeatsByScreen(screen.getId());
        assertEquals(80, seats.size());

        // Verify first and last seat labels
        assertEquals("A1", seats.get(0).getSeatNumber());
        assertEquals("H10", seats.get(seats.size() - 1).getSeatNumber());
    }

    @Test
    @DisplayName("Should reject overlapping show timings on the same auditorium screen")
    void testShowOverlapPrevention() {
        LocalDate testDate = LocalDate.now().plusDays(10);

        // Schedule first show: 10:00 AM (Movie is 181 mins -> ends ~01:15 PM)
        ShowDto firstShowDto = ShowDto.builder()
                .theatreId(1L)
                .screenId(1L)
                .movieId(1L)
                .showDate(testDate)
                .startTime(LocalTime.of(10, 0))
                .build();

        Show show1 = showService.scheduleShow(1L, firstShowDto);
        assertNotNull(show1.getId());

        // Schedule conflicting show at 11:30 AM on the SAME screen
        ShowDto conflictingShowDto = ShowDto.builder()
                .theatreId(1L)
                .screenId(1L)
                .movieId(2L)
                .showDate(testDate)
                .startTime(LocalTime.of(11, 30))
                .build();

        assertThrows(ShowConflictException.class, () -> {
            showService.scheduleShow(1L, conflictingShowDto);
        });
    }
}
