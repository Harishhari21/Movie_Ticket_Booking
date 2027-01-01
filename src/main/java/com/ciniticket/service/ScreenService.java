package com.ciniticket.service;

import com.ciniticket.dto.ScreenDto;
import com.ciniticket.dto.SeatCategoryDto;
import com.ciniticket.entity.Screen;
import com.ciniticket.entity.Seat;
import com.ciniticket.entity.SeatCategory;

import java.util.List;
import java.util.Map;

public interface ScreenService {
    Screen addScreen(Long vendorId, ScreenDto screenDto);
    Screen getScreenById(Long screenId);
    List<Screen> getScreensByTheatre(Long theatreId);
    List<Screen> getAllScreens();
    List<Screen> getScreensByVendor(Long vendorId);
    List<Seat> getSeatsByScreen(Long screenId);
    List<SeatCategory> getSeatCategoriesByScreen(Long screenId);
    SeatCategory saveScreenSeatCategory(Long screenId, Long vendorId, SeatCategoryDto categoryDto);
    void deleteScreenSeatCategory(Long screenId, Long categoryId, Long vendorId);
    void autoDistributeRowCategories(Long screenId, Long vendorId);
    void updateSeatCategoryMappings(Long screenId, Long vendorId, Map<String, Long> rowCategoryMapping);
    void toggleScreenStatus(Long screenId, Long vendorId);
    Screen updateScreenLayout(Long screenId, Long vendorId, ScreenDto screenDto);
    void deleteScreen(Long screenId, Long vendorId);
}
