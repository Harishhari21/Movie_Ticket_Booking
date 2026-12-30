package com.ciniticket.controller.public_view;

import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.City;
import com.ciniticket.entity.Movie;
import com.ciniticket.enums.MovieStatus;
import com.ciniticket.interceptor.AuthInterceptor;
import com.ciniticket.service.CityService;
import com.ciniticket.service.MovieService;
import com.ciniticket.service.ShowService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private CityService cityService;

    @Autowired
    private ShowService showService;

    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        List<City> cities = cityService.getAllActiveCities();
        model.addAttribute("cities", cities);

        // Check if city is selected in session, else default to first city
        Long selectedCityId = (Long) session.getAttribute("SELECTED_CITY_ID");
        String selectedCityName = (String) session.getAttribute("SELECTED_CITY_NAME");

        if (selectedCityId == null && !cities.isEmpty()) {
            UserSessionDto user = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
            City defaultCity = cities.get(0);
            if (user != null && user.getSelectedCity() != null) {
                defaultCity = cities.stream()
                        .filter(c -> c.getCityName().equalsIgnoreCase(user.getSelectedCity().trim()))
                        .findFirst()
                        .orElse(defaultCity);
            }
            selectedCityId = defaultCity.getId();
            selectedCityName = defaultCity.getCityName();
            session.setAttribute("SELECTED_CITY_ID", selectedCityId);
            session.setAttribute("SELECTED_CITY_NAME", selectedCityName);
        }

        model.addAttribute("selectedCityId", selectedCityId);
        model.addAttribute("selectedCityName", selectedCityName);

        // Auto-promote any upcoming movies whose release date has arrived
        movieService.promoteReleasedUpcomingMovies();

        // Load Now Showing (active upcoming shows in selected city) and Upcoming movies (releasing after today or today)
        List<Movie> nowShowing = (selectedCityId != null)
                ? movieService.getMoviesShowingInCity(selectedCityId)
                : movieService.filterMovies(MovieStatus.NOW_SHOWING, null, null, null, null);
        List<Movie> upcoming = movieService.getUpcomingMovies();

        model.addAttribute("nowShowingMovies", nowShowing);
        model.addAttribute("upcomingMovies", upcoming);
        model.addAttribute("advanceBookingMovieIds", showService.getUpcomingMovieIdsWithAdvanceShows(selectedCityId));

        return "public/index";
    }

    @PostMapping("/select-city")
    public String selectCity(@RequestParam("cityId") Long cityId, HttpSession session, HttpServletRequest request) {
        try {
            City city = cityService.getCityById(cityId);
            session.setAttribute("SELECTED_CITY_ID", city.getId());
            session.setAttribute("SELECTED_CITY_NAME", city.getCityName());
            session.setAttribute("SELECTED_CITY_MANUAL", Boolean.TRUE);
        } catch (Exception ignored) {}

        String referer = request.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            return "redirect:/";
        }
        // Remove stale cityId query param so /movies picks up the newly selected session city
        String cleanedReferer = referer.replaceAll("([?&])cityId=[^&]*&?", "$1")
                .replaceAll("[?&]$", "");
        return "redirect:" + cleanedReferer;
    }
}
