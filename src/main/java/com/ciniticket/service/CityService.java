package com.ciniticket.service;

import com.ciniticket.entity.City;

import java.util.List;

public interface CityService {
    City createCity(String cityName, String stateName);
    City updateCity(Long cityId, String cityName, String stateName, boolean active);
    City getCityById(Long cityId);
    List<City> getAllActiveCities();
    List<City> getCitiesWithActiveShows();
    List<City> getAllCities();
    void toggleCityStatus(Long cityId);
}
