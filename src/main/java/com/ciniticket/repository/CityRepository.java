package com.ciniticket.repository;

import com.ciniticket.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {
    List<City> findByActiveTrueOrderByCityNameAsc();
    Optional<City> findByCityNameIgnoreCase(String cityName);

    // Only cities that actually have an active theatre with an upcoming active show
    @Query("SELECT c FROM City c WHERE c.active = true AND EXISTS (" +
           "SELECT s.id FROM Show s WHERE s.theatre.city = c AND s.theatre.active = true " +
           "AND s.active = true AND s.startTime >= :now) " +
           "ORDER BY c.cityName ASC")
    List<City> findCitiesWithUpcomingShows(@Param("now") LocalDateTime now);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM City c WHERE LOWER(c.cityName) = LOWER(:cityName)")
    boolean existsByCityNameIgnoreCase(@Param("cityName") String cityName);
}
