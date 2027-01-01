package com.ciniticket.config;

import com.ciniticket.entity.City;
import com.ciniticket.service.CityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * Makes the city list available to the shared footer/navbar on every page.
 * Handlers that add their own "cities" attribute (register, vendor, admin)
 * overwrite this value, so those pages keep the full city list.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    @Autowired
    private CityService cityService;

    @ModelAttribute("cities")
    public List<City> cities() {
        return cityService.getCitiesWithActiveShows();
    }
}
