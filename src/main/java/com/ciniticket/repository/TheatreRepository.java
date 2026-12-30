package com.ciniticket.repository;

import com.ciniticket.entity.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TheatreRepository extends JpaRepository<Theatre, Long> {
    List<Theatre> findByVendorId(Long vendorId);
    List<Theatre> findByCityIdAndActiveTrue(Long cityId);
    long countByVendorId(Long vendorId);
}
