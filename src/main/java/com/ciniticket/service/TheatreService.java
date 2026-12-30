package com.ciniticket.service;

import com.ciniticket.dto.SeatCategoryDto;
import com.ciniticket.dto.TheatreDto;
import com.ciniticket.entity.SeatCategory;
import com.ciniticket.entity.Theatre;

import java.util.List;

public interface TheatreService {
    Theatre addTheatre(Long vendorId, TheatreDto theatreDto);
    Theatre updateTheatre(Long theatreId, Long vendorId, TheatreDto theatreDto);
    Theatre getTheatreById(Long theatreId);
    List<Theatre> getTheatresByVendor(Long vendorId);
    List<Theatre> getActiveTheatresByCity(Long cityId);
    List<Theatre> getAllTheatres();
    void toggleTheatreStatus(Long theatreId, Long vendorId);
    void deleteTheatre(Long theatreId, Long vendorId);

    // Seat Category Management
    SeatCategory addSeatCategory(Long vendorId, SeatCategoryDto categoryDto);
    List<SeatCategory> getSeatCategoriesByTheatre(Long theatreId);
    void deleteSeatCategory(Long categoryId, Long vendorId);
    void validateTheatreOwnership(Long theatreId, Long vendorId);
}
