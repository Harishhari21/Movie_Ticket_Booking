package com.ciniticket.controller.public_view;

import com.ciniticket.entity.Movie;
import com.ciniticket.entity.Show;
import com.ciniticket.entity.Theatre;
import com.ciniticket.exception.TheatreNotFoundException;
import com.ciniticket.service.CityService;
import com.ciniticket.service.ShowService;
import com.ciniticket.service.TheatreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class PublicTheatreController {

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private ShowService showService;

    @Autowired
    private CityService cityService;

    @GetMapping("/theatres/{id}")
    public String viewTheatre(@PathVariable("id") Long theatreId,
                              @RequestParam(value = "date", required = false)
                              @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                              Model model) {
        Theatre theatre = theatreService.getTheatreById(theatreId);
        if (!theatre.isActive()) {
            throw new TheatreNotFoundException("Theatre not found with id: " + theatreId);
        }

        // Only dates where this theatre actually has active upcoming shows
        List<LocalDate> availableDates = showService.getAvailableDatesForTheatre(theatreId);

        LocalDate selectedDate = LocalDate.now();
        if (!availableDates.isEmpty()) {
            selectedDate = (date != null && availableDates.contains(date))
                    ? date
                    : availableDates.get(0);
        } else if (date != null) {
            selectedDate = date;
        }

        List<Show> shows = availableDates.isEmpty()
                ? Collections.emptyList()
                : showService.getShowsForTheatre(theatreId, selectedDate);

        // Group shows by Movie, keeping earliest-show order
        Map<Movie, List<Show>> showsByMovie = shows.stream()
                .collect(Collectors.groupingBy(Show::getMovie, LinkedHashMap::new, Collectors.toList()));

        model.addAttribute("theatre", theatre);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("availableDates", availableDates);
        model.addAttribute("showsByMovie", showsByMovie);
        model.addAttribute("todayDate", LocalDate.now());
        model.addAttribute("cities", cityService.getCitiesWithActiveShows());

        return "public/theatre-details";
    }
}
