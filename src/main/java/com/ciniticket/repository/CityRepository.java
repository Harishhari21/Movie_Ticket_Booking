package com.ciniticket.repository;

import com.ciniticket.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CityRepository extends JpaRepository<City, Long> {
    List<City> findByActiveTrueOrderByCityNameAsc();
    Optional<City> findByCityNameIgnoreCase(String cityName);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM City c WHERE LOWER(c.cityName) = LOWER(:cityName)")
    boolean existsByCityNameIgnoreCase(@Param("cityName") String cityName);
}
