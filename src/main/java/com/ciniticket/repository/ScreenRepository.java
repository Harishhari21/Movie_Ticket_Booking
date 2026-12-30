package com.ciniticket.repository;

import com.ciniticket.entity.Screen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScreenRepository extends JpaRepository<Screen, Long> {
    List<Screen> findByTheatreId(Long theatreId);
    List<Screen> findByTheatreIdAndActiveTrue(Long theatreId);
    long countByTheatreVendorId(Long vendorId);
}
