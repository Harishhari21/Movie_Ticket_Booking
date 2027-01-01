package com.ciniticket.repository;

import com.ciniticket.entity.Screen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScreenRepository extends JpaRepository<Screen, Long> {
    List<Screen> findByTheatreId(Long theatreId);
    List<Screen> findByTheatreIdAndActiveTrue(Long theatreId);
    List<Screen> findByTheatreVendorIdOrderByTheatreTheatreNameAscScreenNameAsc(Long vendorId);
    List<Screen> findAllByOrderByTheatreTheatreNameAscScreenNameAsc();
    long countByTheatreVendorId(Long vendorId);
    boolean existsByTheatreIdAndScreenNameIgnoreCaseAndIdNot(Long theatreId, String screenName, Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Screen s WHERE s.theatre.id = :theatreId")
    int deleteByTheatreId(@Param("theatreId") Long theatreId);
}
