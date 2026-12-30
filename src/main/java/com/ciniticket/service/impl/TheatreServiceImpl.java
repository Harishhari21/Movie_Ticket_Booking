package com.ciniticket.service.impl;

import com.ciniticket.dto.SeatCategoryDto;
import com.ciniticket.dto.TheatreDto;
import com.ciniticket.entity.City;
import com.ciniticket.entity.SeatCategory;
import com.ciniticket.entity.Theatre;
import com.ciniticket.entity.Vendor;
import com.ciniticket.exception.TheatreNotFoundException;
import com.ciniticket.exception.UnauthorizedAccessException;
import com.ciniticket.repository.CityRepository;
import com.ciniticket.repository.ScreenRepository;
import com.ciniticket.repository.SeatCategoryRepository;
import com.ciniticket.repository.SeatRepository;
import com.ciniticket.repository.ShowRepository;
import com.ciniticket.repository.TheatreRepository;
import com.ciniticket.service.TheatreService;
import com.ciniticket.service.VendorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TheatreServiceImpl implements TheatreService {

    @Autowired
    private TheatreRepository theatreRepository;

    @Autowired
    private CityRepository cityRepository;

    @Autowired
    private SeatCategoryRepository seatCategoryRepository;

    @Autowired
    private VendorService vendorService;

    @Autowired
    private ScreenRepository screenRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private ShowRepository showRepository;

    @Override
    public Theatre addTheatre(Long vendorId, TheatreDto dto) {
        Vendor vendor = vendorService.getVendorById(vendorId);
        City city = cityRepository.findById(dto.getCityId())
                .orElseThrow(() -> new IllegalArgumentException("City not found with id: " + dto.getCityId()));

        Theatre theatre = Theatre.builder()
                .theatreName(dto.getTheatreName().trim())
                .vendor(vendor)
                .city(city)
                .addressLine(dto.getAddressLine().trim())
                .stateName(dto.getStateName().trim())
                .pincode(dto.getPincode().trim())
                .contactPhone(dto.getContactPhone().trim())
                .active(true)
                .build();

        Theatre savedTheatre = theatreRepository.save(theatre);

        // Auto-seed default cinema categories (Silver, Gold, Platinum, Recliner)
        seedDefaultSeatCategories(savedTheatre);

        return savedTheatre;
    }

    private void seedDefaultSeatCategories(Theatre theatre) {
        SeatCategory silver = SeatCategory.builder()
                .theatre(theatre)
                .categoryName("Silver")
                .defaultPrice(new BigDecimal("150.00"))
                .displayOrder(1)
                .colorCode("#94a3b8")
                .build();

        SeatCategory gold = SeatCategory.builder()
                .theatre(theatre)
                .categoryName("Gold")
                .defaultPrice(new BigDecimal("220.00"))
                .displayOrder(2)
                .colorCode("#f59e0b")
                .build();

        SeatCategory platinum = SeatCategory.builder()
                .theatre(theatre)
                .categoryName("Platinum")
                .defaultPrice(new BigDecimal("320.00"))
                .displayOrder(3)
                .colorCode("#6366f1")
                .build();

        SeatCategory recliner = SeatCategory.builder()
                .theatre(theatre)
                .categoryName("Recliner")
                .defaultPrice(new BigDecimal("450.00"))
                .displayOrder(4)
                .colorCode("#ec4899")
                .build();

        seatCategoryRepository.saveAll(List.of(silver, gold, platinum, recliner));
    }

    @Override
    public Theatre updateTheatre(Long theatreId, Long vendorId, TheatreDto dto) {
        validateTheatreOwnership(theatreId, vendorId);
        Theatre theatre = getTheatreById(theatreId);
        City city = cityRepository.findById(dto.getCityId())
                .orElseThrow(() -> new IllegalArgumentException("City not found with id: " + dto.getCityId()));

        theatre.setTheatreName(dto.getTheatreName().trim());
        theatre.setCity(city);
        theatre.setAddressLine(dto.getAddressLine().trim());
        theatre.setStateName(dto.getStateName().trim());
        theatre.setPincode(dto.getPincode().trim());
        theatre.setContactPhone(dto.getContactPhone().trim());

        return theatreRepository.save(theatre);
    }

    @Override
    @Transactional(readOnly = true)
    public Theatre getTheatreById(Long theatreId) {
        return theatreRepository.findById(theatreId)
                .orElseThrow(() -> new TheatreNotFoundException("Theatre not found with id: " + theatreId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Theatre> getTheatresByVendor(Long vendorId) {
        return theatreRepository.findByVendorId(vendorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Theatre> getActiveTheatresByCity(Long cityId) {
        return theatreRepository.findByCityIdAndActiveTrue(cityId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Theatre> getAllTheatres() {
        return theatreRepository.findAll();
    }

    @Override
    public void toggleTheatreStatus(Long theatreId, Long vendorId) {
        validateTheatreOwnership(theatreId, vendorId);
        Theatre theatre = getTheatreById(theatreId);
        theatre.setActive(!theatre.isActive());
        theatreRepository.save(theatre);
    }

    @Override
    public void deleteTheatre(Long theatreId, Long vendorId) {
        validateTheatreOwnership(theatreId, vendorId);
        Theatre theatre = getTheatreById(theatreId);
        long shows = showRepository.countByTheatreId(theatreId);
        if (shows > 0) {
            throw new IllegalStateException("Cannot delete theatre '" + theatre.getTheatreName()
                    + "' because it has " + shows + " show(s). Delete/cancel those shows first so booking history is not lost.");
        }
        // FK-safe order: seats -> seat categories (screen + theatre) -> screens -> theatre.
        // Bulk deletes avoid cascade surprises; shows guard above protects bookings/show-seats.
        seatRepository.deleteByTheatreId(theatreId);
        seatCategoryRepository.deleteByTheatreId(theatreId);
        screenRepository.deleteByTheatreId(theatreId);
        theatreRepository.deleteById(theatreId);
    }

    public static String resolveCategoryColor(String categoryName, String customColor) {
        if (customColor != null && !customColor.isBlank()) {
            return customColor.trim();
        }
        if (categoryName == null) return "#10b981";
        String lower = categoryName.trim().toLowerCase();
        if (lower.contains("silver")) return "#94a3b8";
        if (lower.contains("gold")) return "#f59e0b";
        if (lower.contains("platinum")) return "#6366f1";
        if (lower.contains("recliner") || lower.contains("vip")) return "#ec4899";
        if (lower.contains("balcony")) return "#8b5cf6";
        if (lower.contains("bench")) return "#b45309";
        return "#10b981";
    }

    @Override
    public SeatCategory addSeatCategory(Long vendorId, SeatCategoryDto categoryDto) {
        validateTheatreOwnership(categoryDto.getTheatreId(), vendorId);
        Theatre theatre = getTheatreById(categoryDto.getTheatreId());
        String cleanName = categoryDto.getCategoryName().trim();
        String color = resolveCategoryColor(cleanName, categoryDto.getColorCode());

        // Check if theatre-level category already exists (screen IS NULL)
        Optional<SeatCategory> existingOpt = seatCategoryRepository
                .findByTheatreIdAndScreenIsNullAndCategoryNameIgnoreCase(theatre.getId(), cleanName);
        if (existingOpt.isPresent()) {
            SeatCategory existing = existingOpt.get();
            existing.setDefaultPrice(categoryDto.getDefaultPrice());
            if (categoryDto.getDisplayOrder() != null) {
                existing.setDisplayOrder(categoryDto.getDisplayOrder());
            }
            existing.setColorCode(color);
            return seatCategoryRepository.save(existing);
        }

        SeatCategory category = SeatCategory.builder()
                .theatre(theatre)
                .screen(null)
                .categoryName(cleanName)
                .defaultPrice(categoryDto.getDefaultPrice())
                .displayOrder(categoryDto.getDisplayOrder() != null ? categoryDto.getDisplayOrder() : 1)
                .colorCode(color)
                .build();

        return seatCategoryRepository.save(category);
    }

    @Override
    public void deleteSeatCategory(Long categoryId, Long vendorId) {
        SeatCategory category = seatCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Seat category not found with id: " + categoryId));
        validateTheatreOwnership(category.getTheatre().getId(), vendorId);
        seatCategoryRepository.delete(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatCategory> getSeatCategoriesByTheatre(Long theatreId) {
        return seatCategoryRepository.findByTheatreIdAndScreenIsNullOrderByDisplayOrderAsc(theatreId);
    }

    @Override
    public void validateTheatreOwnership(Long theatreId, Long vendorId) {
        if (vendorId == null) return; // Admin bypass
        Theatre theatre = getTheatreById(theatreId);
        if (!theatre.getVendor().getId().equals(vendorId)) {
            throw new UnauthorizedAccessException("Access denied: You do not have permission to manage this theatre.");
        }
    }
}
