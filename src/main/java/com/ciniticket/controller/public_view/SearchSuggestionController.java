package com.ciniticket.controller.public_view;

import com.ciniticket.repository.MovieRepository;
import com.ciniticket.repository.TheatreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SearchSuggestionController {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private TheatreRepository theatreRepository;

    @GetMapping("/api/search-suggestions")
    public List<Map<String, Object>> searchSuggestions(
            @RequestParam(required = false) String keyword) {
        List<Map<String, Object>> suggestions = new ArrayList<>();
        if (keyword == null || keyword.trim().length() < 2) {
            return suggestions;
        }
        String term = keyword.trim();
        LocalDateTime now = LocalDateTime.now();

        movieRepository.findTitleSuggestions(term, now, LocalDate.now(), PageRequest.of(0, 8))
                .forEach(movie -> suggestions.add(suggestion(movie.getId(), movie.getTitle(), "Movie")));
        theatreRepository.findNameSuggestions(term, now, PageRequest.of(0, 5))
                .forEach(theatre -> suggestions.add(suggestion(theatre.getId(), theatre.getTheatreName(), "Theatre")));
        return suggestions;
    }

    private Map<String, Object> suggestion(Long id, String label, String type) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", id);
        item.put("label", label);
        item.put("type", type);
        return item;
    }
}
