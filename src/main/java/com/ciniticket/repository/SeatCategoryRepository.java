package com.ciniticket.repository;

import com.ciniticket.entity.SeatCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatCategoryRepository extends JpaRepository<SeatCategory, Long> {
    List<SeatCategory> findByTheatreIdOrderByDisplayOrderAsc(Long theatreId);
    List<SeatCategory> findByTheatreIdAndScreenIsNullOrderByDisplayOrderAsc(Long theatreId);
    Optional<SeatCategory> findByTheatreIdAndScreenIsNullAndCategoryNameIgnoreCase(Long theatreId, String categoryName);

    List<SeatCategory> findByScreenIdOrderByDisplayOrderAsc(Long screenId);
    Optional<SeatCategory> findByScreenIdAndCategoryNameIgnoreCase(Long screenId, String categoryName);
}
