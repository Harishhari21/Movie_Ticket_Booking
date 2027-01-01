package com.ciniticket.service.impl;

import com.ciniticket.dto.ShowDto;
import com.ciniticket.dto.ShowSeatStatsDto;
import com.ciniticket.entity.*;
import com.ciniticket.enums.BookingStatus;
import com.ciniticket.enums.MovieStatus;
import com.ciniticket.enums.PaymentStatus;
import com.ciniticket.enums.SeatStatus;
import com.ciniticket.exception.ShowConflictException;
import com.ciniticket.exception.ShowNotFoundException;
import com.ciniticket.repository.BookingRepository;
import com.ciniticket.repository.SeatRepository;
import com.ciniticket.repository.ShowRepository;
import com.ciniticket.repository.ShowSeatRepository;
import com.ciniticket.service.MovieService;
import com.ciniticket.service.PaymentService;
import com.ciniticket.service.ScreenService;
import com.ciniticket.service.ShowService;
import com.ciniticket.service.TheatreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class ShowServiceImpl implements ShowService {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private MovieService movieService;

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private ScreenService screenService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentService paymentService;

    private static final int CLEANING_AND_INTERVAL_MINUTES = 15;

    @Override
    public Show scheduleShow(Long vendorId, ShowDto dto) {
        theatreService.validateTheatreOwnership(dto.getTheatreId(), vendorId);

        Movie movie = movieService.getMovieById(dto.getMovieId());
        Theatre theatre = theatreService.getTheatreById(dto.getTheatreId());
        Screen screen = screenService.getScreenById(dto.getScreenId());

        if (!screen.getTheatre().getId().equals(theatre.getId())) {
            throw new IllegalArgumentException("Selected screen does not belong to the selected theatre.");
        }

        if (movie.getStatus() == MovieStatus.INACTIVE) {
            throw new IllegalArgumentException("Cannot schedule shows for an inactive movie.");
        }

        // Validate Show Date is on or after the movie's Release Date entered by Admin
        if (movie.getReleaseDate() != null && dto.getShowDate().isBefore(movie.getReleaseDate())) {
            throw new IllegalArgumentException(String.format(
                    "Show cannot be scheduled before '%s' release date (%s). Shows are allowed only on or after the release date.",
                    movie.getTitle(),
                    movie.getReleaseDate()));
        }

        // Calculate Start and End Time
        LocalDateTime startDateTime = LocalDateTime.of(dto.getShowDate(), dto.getStartTime());
        if (startDateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Show date and time cannot be in the past.");
        }
        int totalSlotMinutes = movie.getDurationMinutes() + CLEANING_AND_INTERVAL_MINUTES;
        LocalDateTime endDateTime = startDateTime.plusMinutes(totalSlotMinutes);

        // Validate Show Overlap on the same Screen
        List<Show> conflictingShows = showRepository.findConflictingShows(screen.getId(), dto.getShowDate(), startDateTime, endDateTime);
        if (!conflictingShows.isEmpty()) {
            Show conflict = conflictingShows.get(0);
            throw new ShowConflictException(String.format(
                    "Show schedule conflicts with existing show '%s' (%s to %s) on %s.",
                    conflict.getMovie().getTitle(),
                    conflict.getStartTime().toLocalTime(),
                    conflict.getEndTime().toLocalTime(),
                    screen.getScreenName()
            ));
        }

        Show show = Show.builder()
                .movie(movie)
                .theatre(theatre)
                .screen(screen)
                .showDate(dto.getShowDate())
                .startTime(startDateTime)
                .endTime(endDateTime)
                .active(true)
                .build();

        Show savedShow = showRepository.save(show);

        // Instantiate ShowSeat records for all seats belonging to that screen
        List<Seat> physicalSeats = seatRepository.findByScreenIdAndActiveTrueOrderByRowLabelAscColumnNumberAsc(screen.getId());
        List<ShowSeat> showSeats = new ArrayList<>();

        for (Seat seat : physicalSeats) {
            ShowSeat ss = ShowSeat.builder()
                    .show(savedShow)
                    .seat(seat)
                    .price(seat.getCategory().getDefaultPrice())
                    .seatStatus(SeatStatus.AVAILABLE)
                    .version(0L)
                    .build();
            showSeats.add(ss);
        }

        showSeatRepository.saveAll(showSeats);

        return savedShow;
    }

    @Override
    @Transactional(readOnly = true)
    public Show getShowById(Long showId) {
        return showRepository.findById(showId)
                .orElseThrow(() -> new ShowNotFoundException("Show not found with id: " + showId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Show> getShowsByVendor(Long vendorId) {
        return showRepository.findByScreenTheatreVendorIdOrderByIdDesc(vendorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Show> getShowsForMovieInCity(Long movieId, Long cityId, LocalDate date) {
        LocalDate searchDate = (date != null) ? date : LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        List<Show> shows = (cityId != null)
                ? showRepository.findByMovieIdAndTheatreCityIdAndShowDateAndActiveTrue(movieId, cityId, searchDate)
                : showRepository.findByMovieIdAndShowDateAndActiveTrue(movieId, searchDate);
        return shows.stream()
                .filter(s -> !s.getStartTime().isBefore(now))
                .sorted(Comparator.comparing(Show::getStartTime))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocalDate> getAvailableDatesForMovieInCity(Long movieId, Long cityId) {
        return showRepository.findAvailableDatesForMovieInCity(movieId, cityId, LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Show> getShowsForTheatre(Long theatreId, LocalDate date) {
        LocalDate searchDate = (date != null) ? date : LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        return showRepository.findByTheatreIdAndShowDateAndActiveTrueOrderByStartTimeAsc(theatreId, searchDate)
                .stream()
                .filter(s -> !s.getStartTime().isBefore(now))
                .sorted(Comparator.comparing(Show::getStartTime))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocalDate> getAvailableDatesForTheatre(Long theatreId) {
        return showRepository.findAvailableDatesForTheatre(theatreId, LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Long> getUpcomingMovieIdsWithAdvanceShows(Long cityId) {
        return new HashSet<>(showRepository.findUpcomingMovieIdsWithAdvanceShows(cityId, LocalDateTime.now()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Show> getAllShows() {
        return showRepository.findAllByOrderByShowDateDescStartTimeDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowSeat> getShowSeats(Long showId) {
        return showSeatRepository.findByShowIdOrderBySeatRowLabelAscSeatColumnNumberAsc(showId);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, ShowSeatStatsDto> getShowSeatStatsMap(List<Show> shows) {
        Map<Long, ShowSeatStatsDto> result = new HashMap<>();
        if (shows == null || shows.isEmpty()) {
            return result;
        }

        List<Long> showIds = new ArrayList<>();
        for (Show show : shows) {
            showIds.add(show.getId());
            result.put(show.getId(), ShowSeatStatsDto.builder()
                    .totalSeats(show.getScreen() != null && show.getScreen().getTotalSeats() != null ? show.getScreen().getTotalSeats() : 0)
                    .build());
        }

        List<Object[]> rows = showSeatRepository.countSeatStatusesByShowIds(showIds);
        for (Object[] row : rows) {
            Long showId = (Long) row[0];
            SeatStatus status = (SeatStatus) row[1];
            long count = ((Number) row[2]).longValue();
            ShowSeatStatsDto dto = result.get(showId);
            if (dto == null) continue;

            if (status == SeatStatus.BOOKED) {
                dto.setBookedSeats(count);
            } else if (status == SeatStatus.BLOCKED) {
                dto.setBlockedSeats(count);
            } else if (status == SeatStatus.LOCKED) {
                dto.setLockedSeats(count);
            } else if (status == SeatStatus.AVAILABLE) {
                dto.setAvailableSeats(count);
            }
        }

        for (ShowSeatStatsDto dto : result.values()) {
            long summed = dto.getBookedSeats() + dto.getBlockedSeats() + dto.getLockedSeats() + dto.getAvailableSeats();
            if (summed > 0) {
                dto.setTotalSeats(summed);
            }
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public ShowSeatStatsDto computeSeatStats(List<ShowSeat> showSeats) {
        long booked = 0;
        long blocked = 0;
        long locked = 0;
        long available = 0;
        for (ShowSeat ss : showSeats) {
            if (ss.getSeatStatus() == SeatStatus.BOOKED) {
                booked++;
            } else if (ss.getSeatStatus() == SeatStatus.BLOCKED) {
                blocked++;
            } else if (ss.isCurrentlyLocked()) {
                locked++;
            } else {
                available++;
            }
        }
        return ShowSeatStatsDto.builder()
                .totalSeats(showSeats.size())
                .bookedSeats(booked)
                .blockedSeats(blocked)
                .lockedSeats(locked)
                .availableSeats(available)
                .build();
    }

    @Override
    public int updateShowSeatsBlockStatus(Long showId, Long vendorId, List<Long> showSeatIds, boolean block) {
        Show show = getShowById(showId);
        theatreService.validateTheatreOwnership(show.getTheatre().getId(), vendorId);

        if (!show.isActive()) {
            throw new IllegalStateException("Cannot modify seats for a cancelled show.");
        }
        if (showSeatIds == null || showSeatIds.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one seat.");
        }

        List<ShowSeat> seats = showSeatRepository.findByShowIdAndIdsWithLock(showId, showSeatIds);
        if (seats.isEmpty()) {
            throw new IllegalArgumentException("No matching seats found for this show.");
        }

        int changed = 0;
        for (ShowSeat ss : seats) {
            if (block) {
                if (ss.getSeatStatus() == SeatStatus.BOOKED) {
                    throw new IllegalStateException("Seat '" + ss.getSeat().getSeatNumber() + "' is already booked by a customer and cannot be blocked.");
                }
                if (ss.isCurrentlyLocked()) {
                    throw new IllegalStateException("Seat '" + ss.getSeat().getSeatNumber() + "' is currently held by a customer at checkout.");
                }
                if (ss.getSeatStatus() != SeatStatus.BLOCKED) {
                    ss.setSeatStatus(SeatStatus.BLOCKED);
                    ss.setLockedByUser(null);
                    ss.setLockExpiryTime(null);
                    changed++;
                }
            } else {
                if (ss.getSeatStatus() == SeatStatus.BLOCKED) {
                    ss.setSeatStatus(SeatStatus.AVAILABLE);
                    ss.setLockedByUser(null);
                    ss.setLockExpiryTime(null);
                    changed++;
                }
            }
        }

        showSeatRepository.saveAll(seats);
        return changed;
    }

    @Override
    public RowBlockResult updateRowSeatsBlockStatus(Long showId, Long vendorId, List<String> rowLabels, boolean block) {
        Show show = getShowById(showId);
        theatreService.validateTheatreOwnership(show.getTheatre().getId(), vendorId);

        if (!show.isActive()) {
            throw new IllegalStateException("Cannot modify seats for a cancelled show.");
        }
        if (rowLabels == null || rowLabels.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one row (e.g. A, B).");
        }

        List<String> cleanRows = rowLabels.stream()
                .filter(r -> r != null && !r.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
        if (cleanRows.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one row (e.g. A, B).");
        }

        List<ShowSeat> rowSeats = showSeatRepository.findByShowIdAndRowLabelsWithLock(showId, cleanRows);
        int updated = 0;
        int skipped = 0;

        for (ShowSeat ss : rowSeats) {
            if (block) {
                if (ss.getSeatStatus() == SeatStatus.BOOKED || ss.isCurrentlyLocked()) {
                    skipped++;
                } else if (ss.getSeatStatus() != SeatStatus.BLOCKED) {
                    ss.setSeatStatus(SeatStatus.BLOCKED);
                    ss.setLockedByUser(null);
                    ss.setLockExpiryTime(null);
                    updated++;
                }
            } else {
                if (ss.getSeatStatus() == SeatStatus.BLOCKED) {
                    ss.setSeatStatus(SeatStatus.AVAILABLE);
                    ss.setLockedByUser(null);
                    ss.setLockExpiryTime(null);
                    updated++;
                }
            }
        }

        showSeatRepository.saveAll(rowSeats);
        return new RowBlockResult(updated, skipped);
    }

    @Override
    public void cancelShow(Long showId, Long vendorId) {
        Show show = getShowById(showId);
        theatreService.validateTheatreOwnership(show.getTheatre().getId(), vendorId);

        if (!show.isActive()) {
            throw new IllegalStateException("Show is already cancelled.");
        }

        if (!LocalDateTime.now().isBefore(show.getStartTime())) {
            throw new IllegalStateException("Cannot cancel a show that has already started or completed.");
        }

        show.setActive(false);
        showRepository.save(show);

        // Release all booked/locked seats for the cancelled show
        showSeatRepository.resetSeatsForShow(showId);

        // Cancel all customer bookings for this show and refund confirmed ones
        List<Booking> showBookings = bookingRepository.findByShowIdOrderByBookingDateDesc(showId);
        List<Booking> updatedBookings = new ArrayList<>();
        for (Booking booking : showBookings) {
            if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
                paymentService.refundPayment(booking);
                booking.setBookingStatus(BookingStatus.CANCELLED);
                booking.setPaymentStatus(PaymentStatus.REFUNDED);
                updatedBookings.add(booking);
            } else if (booking.getBookingStatus() == BookingStatus.PENDING) {
                booking.setBookingStatus(BookingStatus.CANCELLED);
                booking.setPaymentStatus(PaymentStatus.FAILED);
                updatedBookings.add(booking);
            }
        }
        if (!updatedBookings.isEmpty()) {
            bookingRepository.saveAll(updatedBookings);
        }
    }
}
