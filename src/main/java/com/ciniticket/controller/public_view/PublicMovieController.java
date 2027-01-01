package com.ciniticket.controller.public_view;

import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.*;
import com.ciniticket.enums.MovieStatus;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.CityService;
import com.ciniticket.service.MasterDataService;
import com.ciniticket.service.MovieService;
import com.ciniticket.repository.TheatreRepository;
import com.ciniticket.service.ShowService;
import com.ciniticket.util.PaginationUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class PublicMovieController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private ShowService showService;

    @Autowired
    private CityService cityService;

    @Autowired
    private MasterDataService masterDataService;

    @Autowired
    private TheatreRepository theatreRepository;

    private Long resolveSessionCityId(HttpSession session, List<City> activeCities) {
        Long sessionCityId = (Long) session.getAttribute("SELECTED_CITY_ID");
        if (sessionCityId != null) {
            return sessionCityId;
        }
        if (activeCities.isEmpty()) {
            return null;
        }
        City defaultCity = activeCities.stream()
                .filter(c -> c.getCityName().equalsIgnoreCase("Hyderabad"))
                .findFirst()
                .orElse(activeCities.get(0));
        session.setAttribute("SELECTED_CITY_ID", defaultCity.getId());
        session.setAttribute("SELECTED_CITY_NAME", defaultCity.getCityName());
        return defaultCity.getId();
    }

    @GetMapping("/movies")
    public String browseMovies(@RequestParam(value = "status", required = false) MovieStatus status,
                               @RequestParam(value = "cityId", required = false) Long cityId,
                               @RequestParam(value = "languageId", required = false) Long languageId,
                               @RequestParam(value = "genreId", required = false) Long genreId,
                               @RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                               @RequestParam(value = "reset", required = false) Boolean reset,
                               @RequestParam(value = "page", defaultValue = "0") int page,
                               Model model,
                               HttpSession session) {
        if (status == MovieStatus.INACTIVE) {
            status = null;
        }
        List<City> activeCities = cityService.getAllActiveCities();
        Long sessionCityId = resolveSessionCityId(session, activeCities);

        // Default Hyderabad; cityId=0 explicitly means "All Cities"; reset returns to Hyderabad
        Long effectiveCityId;
        if (Boolean.TRUE.equals(reset)) {
            City hyderabad = activeCities.stream()
                    .filter(c -> c.getCityName().equalsIgnoreCase("Hyderabad"))
                    .findFirst().orElse(null);
            effectiveCityId = (hyderabad != null) ? hyderabad.getId() : sessionCityId;
            if (hyderabad != null) {
                session.setAttribute("SELECTED_CITY_ID", hyderabad.getId());
                session.setAttribute("SELECTED_CITY_NAME", hyderabad.getCityName());
                session.removeAttribute("SELECTED_CITY_MANUAL");
            }
            status = null; languageId = null; genreId = null; keyword = null; date = null;
        } else if (cityId == null) {
            effectiveCityId = sessionCityId;
        } else if (cityId == 0L) {
            effectiveCityId = null;
        } else {
            effectiveCityId = cityId;
            activeCities.stream()
                    .filter(c -> c.getId().equals(cityId))
                    .findFirst()
                    .ifPresent(c -> {
                        session.setAttribute("SELECTED_CITY_ID", c.getId());
                        session.setAttribute("SELECTED_CITY_NAME", c.getCityName());
                        session.setAttribute("SELECTED_CITY_MANUAL", Boolean.TRUE);
                    });
        }

        // Auto-promote any upcoming movies whose release date has arrived
        movieService.promoteReleasedUpcomingMovies();

        org.springframework.data.domain.Page<Movie> movies = PaginationUtil.paginate(
                movieService.filterMovies(status, effectiveCityId, languageId, genreId, keyword, date), page, 12);

        // Matching theatre cards shown above movie results for theatre-name searches
        List<Theatre> matchingTheatres = Collections.emptyList();
        if (keyword != null && !keyword.trim().isEmpty()) {
            matchingTheatres = theatreRepository
                    .findNameSuggestions(keyword.trim(), java.time.LocalDateTime.now(), PageRequest.of(0, 5))
                    .stream()
                    .filter(t -> effectiveCityId == null || t.getCity().getId().equals(effectiveCityId))
                    .toList();
        }
        model.addAttribute("matchingTheatres", matchingTheatres);
        model.addAttribute("movies", movies);
        model.addAttribute("advanceBookingMovieIds", showService.getUpcomingMovieIdsWithAdvanceShows(effectiveCityId));
        model.addAttribute("cities", activeCities);
        model.addAttribute("languages", masterDataService.getAllLanguages());
        model.addAttribute("genres", masterDataService.getAllGenres());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedCityId", effectiveCityId);
        model.addAttribute("selectedLanguageId", languageId);
        model.addAttribute("selectedGenreId", genreId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedDate", date);
        model.addAttribute("todayDate", LocalDate.now());
        model.addAttribute("tomorrowDate", LocalDate.now().plusDays(1));
        java.util.Map<String, Object> filterParams = new java.util.LinkedHashMap<>();
        filterParams.put("status", status);
        filterParams.put("cityId", effectiveCityId != null ? effectiveCityId : 0);
        filterParams.put("languageId", languageId);
        filterParams.put("genreId", genreId);
        filterParams.put("keyword", keyword);
        filterParams.put("date", date);
        model.addAttribute("paginationQuery", PaginationUtil.queryString(filterParams));

        return "public/movies";
    }

    @GetMapping("/movie/{id}")
    public String viewMovieDetails(@PathVariable("id") Long movieId,
                                   @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                   Model model,
                                   HttpSession session) {
        Movie movie = movieService.getMovieById(movieId);
        LocalDate selectedDate = (date != null) ? date : LocalDate.now();

        List<City> activeCities = cityService.getAllActiveCities();
        Long cityId = resolveSessionCityId(session, activeCities);

        // Only dates where this movie actually has active upcoming shows in the selected city
        List<LocalDate> availableDates = showService.getAvailableDatesForMovieInCity(movieId, cityId);

        if (!availableDates.isEmpty()) {
            if (date == null || !availableDates.contains(date)) {
                selectedDate = availableDates.get(0);
            }
        }

        // Get Shows in selected city and date (only if there are available dates)
        List<Show> shows = availableDates.isEmpty()
                ? Collections.emptyList()
                : showService.getShowsForMovieInCity(movieId, cityId, selectedDate);

        // Group shows by Theatre
        Map<Theatre, List<Show>> showsByTheatre = shows.stream()
                .collect(Collectors.groupingBy(Show::getTheatre, LinkedHashMap::new, Collectors.toList()));

        model.addAttribute("movie", movie);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("availableDates", availableDates);
        model.addAttribute("showsByTheatre", showsByTheatre);
        model.addAttribute("cities", cityService.getAllActiveCities());

        return "public/movie-details";
    }
}
