package com.ciniticket.repository;

import com.ciniticket.entity.SeatCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM SeatCategory c WHERE c.screen.id = :screenId")
    int deleteByScreenId(@Param("screenId") Long screenId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM SeatCategory c WHERE c.theatre.id = :theatreId")
    int deleteByTheatreId(@Param("theatreId") Long theatreId);
}
