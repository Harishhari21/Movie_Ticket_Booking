package com.ciniticket.service.impl;

import com.ciniticket.entity.ShowSeat;
import com.ciniticket.entity.User;
import com.ciniticket.enums.SeatStatus;
import com.ciniticket.exception.SeatNotAvailableException;
import com.ciniticket.repository.ShowSeatRepository;
import com.ciniticket.repository.UserRepository;
import com.ciniticket.service.SeatLockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SeatLockServiceImpl implements SeatLockService {

    private static final Logger log = LoggerFactory.getLogger(SeatLockServiceImpl.class);
    private static final int SEAT_LOCK_TTL_MINUTES = 8;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<ShowSeat> lockSeats(Long showId, List<Long> showSeatIds, Long userId) {
        if (showSeatIds == null || showSeatIds.isEmpty()) {
            throw new IllegalArgumentException("No seats selected for locking.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // 1. Acquire pessimistic write lock on selected show seat rows
        List<ShowSeat> selectedSeats = showSeatRepository.findByShowIdAndIdsWithLock(showId, showSeatIds);

        if (selectedSeats.size() != showSeatIds.size()) {
            throw new SeatNotAvailableException("One or more selected seats could not be found for this show.");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lockExpiry = now.plusMinutes(SEAT_LOCK_TTL_MINUTES);

        // 2. Validate seat availability
        for (ShowSeat ss : selectedSeats) {
            if (ss.getSeatStatus() == SeatStatus.BOOKED) {
                throw new SeatNotAvailableException("Seat '" + ss.getSeat().getSeatNumber() + "' has already been booked. Please choose another seat.");
            }

            if (ss.getSeatStatus() == SeatStatus.BLOCKED) {
                throw new SeatNotAvailableException("Seat '" + ss.getSeat().getSeatNumber() + "' is blocked by the cinema and unavailable for booking.");
            }

            if (ss.getSeatStatus() == SeatStatus.LOCKED) {
                // If lock is still valid and owned by a DIFFERENT user
                if (ss.getLockExpiryTime() != null && ss.getLockExpiryTime().isAfter(now)) {
                    if (ss.getLockedByUser() != null && !ss.getLockedByUser().getId().equals(userId)) {
                        throw new SeatNotAvailableException("Seat '" + ss.getSeat().getSeatNumber() + "' is temporarily on hold by another customer. Please select another seat.");
                    }
                }
            }
        }

        // 3. Mark seats as LOCKED
        for (ShowSeat ss : selectedSeats) {
            ss.setSeatStatus(SeatStatus.LOCKED);
            ss.setLockedByUser(user);
            ss.setLockExpiryTime(lockExpiry);
        }

        List<ShowSeat> savedSeats = showSeatRepository.saveAll(selectedSeats);
        log.info("Successfully locked {} seats for user {} with expiry {}", savedSeats.size(), userId, lockExpiry);
        return savedSeats;
    }

    @Override
    @Transactional
    public void releaseSeatLocks(List<Long> showSeatIds) {
        if (showSeatIds == null || showSeatIds.isEmpty()) return;

        List<ShowSeat> seats = showSeatRepository.findAllByIdWithPessimisticLock(showSeatIds);
        for (ShowSeat ss : seats) {
            if (ss.getSeatStatus() == SeatStatus.LOCKED) {
                ss.setSeatStatus(SeatStatus.AVAILABLE);
                ss.setLockedByUser(null);
                ss.setLockExpiryTime(null);
            }
        }
        showSeatRepository.saveAll(seats);
        log.info("Released locks on {} seats.", seats.size());
    }

    @Override
    @Scheduled(fixedRate = 60000) // Runs every 60 seconds
    @Transactional
    public void cleanExpiredSeatLocks() {
        int releasedCount = showSeatRepository.releaseExpiredLocks(LocalDateTime.now());
        if (releasedCount > 0) {
            log.info("Background cleaner released {} expired seat locks.", releasedCount);
        }
    }
}
