package com.ciniticket.service.impl;

import com.ciniticket.entity.City;
import com.ciniticket.repository.CityRepository;
import com.ciniticket.service.CityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CityServiceImpl implements CityService {

    @Autowired
    private CityRepository cityRepository;

    @Override
    public City createCity(String cityName, String stateName) {
        if (cityName == null || cityName.isBlank()) {
            throw new IllegalArgumentException("City name is required.");
        }
        if (stateName == null || stateName.isBlank()) {
            throw new IllegalArgumentException("State name is required.");
        }
        if (cityRepository.existsByCityNameIgnoreCase(cityName.trim())) {
            throw new IllegalArgumentException("City '" + cityName + "' already exists.");
        }
        City city = City.builder()
                .cityName(cityName.trim())
                .stateName(stateName.trim())
                .active(true)
                .build();
        return cityRepository.save(city);
    }

    @Override
    public City updateCity(Long cityId, String cityName, String stateName, boolean active) {
        City city = getCityById(cityId);
        city.setCityName(cityName.trim());
        city.setStateName(stateName.trim());
        city.setActive(active);
        return cityRepository.save(city);
    }

    @Override
    @Transactional(readOnly = true)
    public City getCityById(Long cityId) {
        return cityRepository.findById(cityId)
                .orElseThrow(() -> new IllegalArgumentException("City not found with id: " + cityId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<City> getAllActiveCities() {
        return cityRepository.findByActiveTrueOrderByCityNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<City> getCitiesWithActiveShows() {
        List<City> cities = cityRepository.findCitiesWithUpcomingShows(LocalDateTime.now());
        // Fall back to all active cities so selectors are never empty
        return cities.isEmpty() ? getAllActiveCities() : cities;
    }

    @Override
    @Transactional(readOnly = true)
    public List<City> getAllCities() {
        return cityRepository.findAll();
    }

    @Override
    public void toggleCityStatus(Long cityId) {
        City city = getCityById(cityId);
        city.setActive(!city.isActive());
        cityRepository.save(city);
    }
}
