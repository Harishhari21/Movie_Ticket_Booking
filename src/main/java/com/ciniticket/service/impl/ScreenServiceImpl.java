package com.ciniticket.service.impl;

import com.ciniticket.dto.ScreenDto;
import com.ciniticket.dto.SeatCategoryDto;
import com.ciniticket.entity.Screen;
import com.ciniticket.entity.Seat;
import com.ciniticket.entity.SeatCategory;
import com.ciniticket.entity.Theatre;
import com.ciniticket.exception.ScreenNotFoundException;
import com.ciniticket.repository.ScreenRepository;
import com.ciniticket.repository.SeatCategoryRepository;
import com.ciniticket.repository.SeatRepository;
import com.ciniticket.repository.ShowRepository;
import com.ciniticket.repository.ShowSeatRepository;
import com.ciniticket.service.ScreenService;
import com.ciniticket.service.TheatreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class ScreenServiceImpl implements ScreenService {

    @Autowired
    private ScreenRepository screenRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private SeatCategoryRepository seatCategoryRepository;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private ShowRepository showRepository;

    @Override
    public Screen addScreen(Long vendorId, ScreenDto dto) {
        theatreService.validateTheatreOwnership(dto.getTheatreId(), vendorId);
        Theatre theatre = theatreService.getTheatreById(dto.getTheatreId());

        int totalCapacity = dto.getTotalRows() * dto.getTotalColumns();

        Screen screen = Screen.builder()
                .theatre(theatre)
                .screenName(dto.getScreenName().trim())
                .totalRows(dto.getTotalRows())
                .totalColumns(dto.getTotalColumns())
                .totalSeats(totalCapacity)
                .screenType(dto.getScreenType())
                .active(true)
                .build();

        Screen savedScreen = screenRepository.save(screen);

        // Automatically generate physical seats for the screen
        generateSeatsForScreen(savedScreen, dto.getRowCategoryMapping(), dto.getStartingRowLabel(), dto.getStartingColumnNumber());

        return savedScreen;
    }

    private List<SeatCategory> ensureScreenCategories(Screen screen) {
        List<SeatCategory> screenCategories = seatCategoryRepository.findByScreenIdOrderByDisplayOrderAsc(screen.getId());
        if (!screenCategories.isEmpty()) {
            return screenCategories;
        }

        // Clone theatre template categories (screen IS NULL) into independent per-screen categories
        List<SeatCategory> theatreDefaults = seatCategoryRepository
                .findByTheatreIdAndScreenIsNullOrderByDisplayOrderAsc(screen.getTheatre().getId());
        List<SeatCategory> created = new ArrayList<>();

        if (theatreDefaults.isEmpty()) {
            created.add(SeatCategory.builder().theatre(screen.getTheatre()).screen(screen).categoryName("Silver").defaultPrice(new BigDecimal("150.00")).displayOrder(1).colorCode("#94a3b8").build());
            created.add(SeatCategory.builder().theatre(screen.getTheatre()).screen(screen).categoryName("Gold").defaultPrice(new BigDecimal("220.00")).displayOrder(2).colorCode("#f59e0b").build());
            created.add(SeatCategory.builder().theatre(screen.getTheatre()).screen(screen).categoryName("Platinum").defaultPrice(new BigDecimal("320.00")).displayOrder(3).colorCode("#6366f1").build());
            created.add(SeatCategory.builder().theatre(screen.getTheatre()).screen(screen).categoryName("Recliner").defaultPrice(new BigDecimal("450.00")).displayOrder(4).colorCode("#ec4899").build());
        } else {
            for (SeatCategory tpl : theatreDefaults) {
                created.add(SeatCategory.builder()
                        .theatre(screen.getTheatre())
                        .screen(screen)
                        .categoryName(tpl.getCategoryName())
                        .defaultPrice(tpl.getDefaultPrice())
                        .displayOrder(tpl.getDisplayOrder())
                        .colorCode(TheatreServiceImpl.resolveCategoryColor(tpl.getCategoryName(), tpl.getColorCode()))
                        .build());
            }
        }

        List<SeatCategory> savedScreenCategories = seatCategoryRepository.saveAll(created);

        // Migrate any existing physical seats on this screen that still point to theatre-level categories
        List<Seat> existingSeats = seatRepository.findByScreenIdOrderByRowLabelAscColumnNumberAsc(screen.getId());
        if (!existingSeats.isEmpty()) {
            Map<String, SeatCategory> byLowerName = new HashMap<>();
            for (SeatCategory sc : savedScreenCategories) {
                byLowerName.put(sc.getCategoryName().trim().toLowerCase(), sc);
            }
            SeatCategory fallback = savedScreenCategories.get(0);
            boolean updatedAny = false;
            for (Seat seat : existingSeats) {
                if (seat.getCategory().getScreen() == null || !seat.getCategory().getScreen().getId().equals(screen.getId())) {
                    String key = seat.getCategory().getCategoryName().trim().toLowerCase();
                    seat.setCategory(byLowerName.getOrDefault(key, fallback));
                    updatedAny = true;
                }
            }
            if (updatedAny) {
                seatRepository.saveAll(existingSeats);
            }
        }

        return savedScreenCategories;
    }

    private static String toRowLabel(int rowIndex) {
        // A..Z, AA..AZ, BA.. (same as before for the first 52 rows)
        StringBuilder sb = new StringBuilder();
        int n = rowIndex;
        do {
            sb.insert(0, (char) ('A' + (n % 26)));
            n = n / 26 - 1;
        } while (n >= 0);
        return sb.toString();
    }

    static int rowLabelToIndex(String label) {
        if (label == null || label.isBlank()) return 0;
        String s = label.trim().toUpperCase();
        if (!s.matches("[A-Z]{1,2}")) {
            throw new IllegalArgumentException("Starting row must be 1-2 letters, e.g. A or AA.");
        }
        int value = 0;
        for (char c : s.toCharArray()) value = value * 26 + (c - 'A' + 1);
        return value - 1;
    }

    private void generateSeatsForScreen(Screen screen, Map<String, Long> rowCategoryMapping, String startingRowLabel, Integer startingColumnNumber) {
        List<SeatCategory> categories = ensureScreenCategories(screen);
        if (categories.isEmpty()) {
            throw new IllegalStateException("Theatre must have at least one seat category before adding a screen.");
        }

        SeatCategory defaultCategory = categories.get(0);
        List<Seat> seatsToSave = new ArrayList<>();

        int startRow = rowLabelToIndex(startingRowLabel);
        int startCol = (startingColumnNumber == null || startingColumnNumber < 1) ? 1 : startingColumnNumber;
        for (int r = 0; r < screen.getTotalRows(); r++) {
            String rowLabel = toRowLabel(startRow + r);

            // Determine category for this row
            SeatCategory assignedCategory = defaultCategory;
            if (rowCategoryMapping != null && rowCategoryMapping.containsKey(rowLabel)) {
                Long catId = rowCategoryMapping.get(rowLabel);
                assignedCategory = categories.stream()
                        .filter(c -> c.getId().equals(catId))
                        .findFirst()
                        .orElse(defaultCategory);
            } else {
                // Tier distribution default: Front rows (A) lowest displayOrder, back rows highest displayOrder
                int catIndex = Math.min(r * categories.size() / screen.getTotalRows(), categories.size() - 1);
                assignedCategory = categories.get(catIndex);
            }

            for (int col = startCol; col < startCol + screen.getTotalColumns(); col++) {
                String seatNumber = rowLabel + col;
                Seat seat = Seat.builder()
                        .screen(screen)
                        .category(assignedCategory)
                        .rowLabel(rowLabel)
                        .columnNumber(col)
                        .seatNumber(seatNumber)
                        .active(true)
                        .build();
                seatsToSave.add(seat);
            }
        }

        seatRepository.saveAll(seatsToSave);
    }

    @Override
    @Transactional(readOnly = true)
    public Screen getScreenById(Long screenId) {
        return screenRepository.findById(screenId)
                .orElseThrow(() -> new ScreenNotFoundException("Screen not found with id: " + screenId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Screen> getScreensByTheatre(Long theatreId) {
        return screenRepository.findByTheatreId(theatreId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Screen> getAllScreens() {
        return screenRepository.findAllByOrderByTheatreTheatreNameAscScreenNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Screen> getScreensByVendor(Long vendorId) {
        return screenRepository.findByTheatreVendorIdOrderByTheatreTheatreNameAscScreenNameAsc(vendorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seat> getSeatsByScreen(Long screenId) {
        return seatRepository.findByScreenIdAndActiveTrueOrderByRowLabelAscColumnNumberAsc(screenId);
    }

    @Override
    public List<SeatCategory> getSeatCategoriesByScreen(Long screenId) {
        Screen screen = getScreenById(screenId);
        return ensureScreenCategories(screen);
    }

    @Override
    public SeatCategory saveScreenSeatCategory(Long screenId, Long vendorId, SeatCategoryDto dto) {
        Screen screen = getScreenById(screenId);
        theatreService.validateTheatreOwnership(screen.getTheatre().getId(), vendorId);
        ensureScreenCategories(screen);

        String cleanName = dto.getCategoryName().trim();
        String color = TheatreServiceImpl.resolveCategoryColor(cleanName, dto.getColorCode());

        Optional<SeatCategory> existingOpt = seatCategoryRepository.findByScreenIdAndCategoryNameIgnoreCase(screenId, cleanName);
        if (existingOpt.isPresent()) {
            SeatCategory existing = existingOpt.get();
            existing.setDefaultPrice(dto.getDefaultPrice());
            if (dto.getDisplayOrder() != null) {
                existing.setDisplayOrder(dto.getDisplayOrder());
            }
            existing.setColorCode(color);
            SeatCategory saved = seatCategoryRepository.saveAndFlush(existing);
            showSeatRepository.syncUpcomingShowSeatPricesByScreen(screenId, LocalDateTime.now());
            return saved;
        }

        SeatCategory category = SeatCategory.builder()
                .theatre(screen.getTheatre())
                .screen(screen)
                .categoryName(cleanName)
                .defaultPrice(dto.getDefaultPrice())
                .displayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 1)
                .colorCode(color)
                .build();
        return seatCategoryRepository.save(category);
    }

    @Override
    public void deleteScreenSeatCategory(Long screenId, Long categoryId, Long vendorId) {
        Screen screen = getScreenById(screenId);
        theatreService.validateTheatreOwnership(screen.getTheatre().getId(), vendorId);

        SeatCategory category = seatCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Seat category not found with id: " + categoryId));
        if (category.getScreen() == null || !category.getScreen().getId().equals(screenId)) {
            throw new IllegalArgumentException("Category does not belong to this screen.");
        }

        long assignedSeats = seatRepository.countByScreenIdAndCategoryId(screenId, categoryId);
        if (assignedSeats > 0) {
            throw new IllegalStateException("Cannot delete tier '" + category.getCategoryName() + "' while " + assignedSeats + " seats on this screen use it. Reassign those rows to another tier first.");
        }

        seatCategoryRepository.delete(category);
    }

    @Override
    public void autoDistributeRowCategories(Long screenId, Long vendorId) {
        Screen screen = getScreenById(screenId);
        theatreService.validateTheatreOwnership(screen.getTheatre().getId(), vendorId);

        List<SeatCategory> categories = ensureScreenCategories(screen);
        List<Seat> seats = seatRepository.findByScreenIdOrderByRowLabelAscColumnNumberAsc(screenId);
        if (categories.isEmpty() || seats.isEmpty()) return;

        // Collect distinct row labels in order
        List<String> rowLabels = seats.stream().map(Seat::getRowLabel).distinct().toList();
        Map<String, SeatCategory> targetByRow = new HashMap<>();
        int totalRows = rowLabels.size();
        for (int r = 0; r < totalRows; r++) {
            int catIndex = Math.min(r * categories.size() / totalRows, categories.size() - 1);
            targetByRow.put(rowLabels.get(r), categories.get(catIndex));
        }

        for (Seat seat : seats) {
            SeatCategory target = targetByRow.get(seat.getRowLabel());
            if (target != null) {
                seat.setCategory(target);
            }
        }
        seatRepository.saveAll(seats);
        seatRepository.flush();
        showSeatRepository.syncUpcomingShowSeatPricesByScreen(screenId, LocalDateTime.now());
    }

    @Override
    public void updateSeatCategoryMappings(Long screenId, Long vendorId, Map<String, Long> rowCategoryMapping) {
        Screen screen = getScreenById(screenId);
        theatreService.validateTheatreOwnership(screen.getTheatre().getId(), vendorId);
        ensureScreenCategories(screen);

        List<Seat> seats = seatRepository.findByScreenIdOrderByRowLabelAscColumnNumberAsc(screenId);
        Map<Long, SeatCategory> cache = new HashMap<>();
        for (Seat seat : seats) {
            if (rowCategoryMapping.containsKey(seat.getRowLabel())) {
                Long categoryId = rowCategoryMapping.get(seat.getRowLabel());
                SeatCategory cat = cache.computeIfAbsent(categoryId, id ->
                        seatCategoryRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Invalid category id: " + id)));
                if (cat.getScreen() == null || !cat.getScreen().getId().equals(screenId)) {
                    throw new IllegalArgumentException("Selected tier does not belong to this screen.");
                }
                seat.setCategory(cat);
            }
        }
        seatRepository.saveAll(seats);
        seatRepository.flush();
        showSeatRepository.syncUpcomingShowSeatPricesByScreen(screenId, LocalDateTime.now());
    }

    @Override
    public void toggleScreenStatus(Long screenId, Long vendorId) {
        Screen screen = getScreenById(screenId);
        theatreService.validateTheatreOwnership(screen.getTheatre().getId(), vendorId);
        screen.setActive(!screen.isActive());
        screenRepository.save(screen);
    }

    @Override
    public Screen updateScreenLayout(Long screenId, Long vendorId, ScreenDto dto) {
        Screen screen = getScreenById(screenId);
        theatreService.validateTheatreOwnership(screen.getTheatre().getId(), vendorId);
        long shows = showRepository.countByScreenId(screenId);
        if (shows > 0) {
            throw new IllegalStateException("Cannot change seat layout for '" + screen.getScreenName()
                    + "' because it has " + shows + " show(s). Delete/cancel those shows first so existing bookings are not affected.");
        }
        if (dto.getScreenName() != null && !dto.getScreenName().isBlank()
                && screenRepository.existsByTheatreIdAndScreenNameIgnoreCaseAndIdNot(
                        screen.getTheatre().getId(), dto.getScreenName().trim(), screenId)) {
            throw new IllegalArgumentException("Another screen with this name already exists in this theatre.");
        }
        // Validate starting row early, before touching existing seats.
        int startRow = rowLabelToIndex(dto.getStartingRowLabel());
        if (startRow + dto.getTotalRows() > 52) {
            throw new IllegalArgumentException("Rows go beyond AZ. Reduce rows or choose an earlier starting row.");
        }
        ensureScreenCategories(screen);
        // Preserve tier per row position (front row stays front-row tier, etc.)
        List<Seat> oldSeats = seatRepository.findByScreenIdOrderByRowLabelAscColumnNumberAsc(screenId);
        List<Long> categoryByRowPosition = new ArrayList<>();
        String lastRow = null;
        for (Seat seat : oldSeats) {
            if (!seat.getRowLabel().equals(lastRow)) {
                categoryByRowPosition.add(seat.getCategory().getId());
                lastRow = seat.getRowLabel();
            }
        }
        Map<String, Long> mapping = new HashMap<>();
        for (int r = 0; r < dto.getTotalRows() && r < categoryByRowPosition.size(); r++) {
            mapping.put(toRowLabel(startRow + r), categoryByRowPosition.get(r));
        }
        seatRepository.deleteByScreenId(screenId);
        Screen fresh = getScreenById(screenId);
        if (dto.getScreenName() != null && !dto.getScreenName().isBlank()) fresh.setScreenName(dto.getScreenName().trim());
        if (dto.getScreenType() != null) fresh.setScreenType(dto.getScreenType());
        fresh.setTotalRows(dto.getTotalRows());
        fresh.setTotalColumns(dto.getTotalColumns());
        fresh.setTotalSeats(dto.getTotalRows() * dto.getTotalColumns());
        Screen saved = screenRepository.saveAndFlush(fresh);
        generateSeatsForScreen(saved, mapping, dto.getStartingRowLabel(), dto.getStartingColumnNumber());
        return saved;
    }

    @Override
    public void deleteScreen(Long screenId, Long vendorId) {
        Screen screen = getScreenById(screenId);
        theatreService.validateTheatreOwnership(screen.getTheatre().getId(), vendorId);
        long shows = showRepository.countByScreenId(screenId);
        if (shows > 0) {
            throw new IllegalStateException("Cannot delete screen '" + screen.getScreenName()
                    + "' because it has " + shows + " show(s). Delete/cancel those shows first so booking history is not lost.");
        }
        seatRepository.deleteByScreenId(screenId);
        seatCategoryRepository.deleteByScreenId(screenId);
        screenRepository.deleteById(screenId);
    }
}
