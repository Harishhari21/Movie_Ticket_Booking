package com.ciniticket.repository;

import com.ciniticket.entity.Theatre;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TheatreRepository extends JpaRepository<Theatre, Long> {
    List<Theatre> findByVendorId(Long vendorId);
    List<Theatre> findByCityIdAndActiveTrue(Long cityId);
    long countByVendorId(Long vendorId);

    @Query("SELECT t FROM Theatre t WHERE t.active = true AND " +
           "LOWER(t.theatreName) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) AND " +
           "EXISTS (SELECT s.id FROM Show s WHERE s.theatre = t AND s.active = true " +
           "        AND s.movie.status = com.ciniticket.enums.MovieStatus.NOW_SHOWING " +
           "        AND s.startTime >= :now) " +
           "ORDER BY t.theatreName ASC")
    List<Theatre> findNameSuggestions(@Param("keyword") String keyword,
                                      @Param("now") LocalDateTime now,
                                      Pageable pageable);
}
