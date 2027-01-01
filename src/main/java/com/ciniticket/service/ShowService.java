package com.ciniticket.service;

import com.ciniticket.dto.ShowDto;
import com.ciniticket.dto.ShowSeatStatsDto;
import com.ciniticket.entity.Show;
import com.ciniticket.entity.ShowSeat;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ShowService {
    record RowBlockResult(int updatedCount, int skippedCount) {}

    Show scheduleShow(Long vendorId, ShowDto showDto);
    Show getShowById(Long showId);
    List<Show> getShowsByVendor(Long vendorId);
    List<Show> getShowsForMovieInCity(Long movieId, Long cityId, LocalDate date);
    List<LocalDate> getAvailableDatesForMovieInCity(Long movieId, Long cityId);
    List<Show> getShowsForTheatre(Long theatreId, LocalDate date);
    List<LocalDate> getAvailableDatesForTheatre(Long theatreId);
    Set<Long> getUpcomingMovieIdsWithAdvanceShows(Long cityId);
    List<Show> getAllShows();
    List<ShowSeat> getShowSeats(Long showId);
    Map<Long, ShowSeatStatsDto> getShowSeatStatsMap(List<Show> shows);
    ShowSeatStatsDto computeSeatStats(List<ShowSeat> showSeats);
    int updateShowSeatsBlockStatus(Long showId, Long vendorId, List<Long> showSeatIds, boolean block);
    RowBlockResult updateRowSeatsBlockStatus(Long showId, Long vendorId, List<String> rowLabels, boolean block);
    void cancelShow(Long showId, Long vendorId);
}
