package com.ciniticket.service;

import com.ciniticket.entity.ShowSeat;

import java.util.List;

public interface SeatLockService {
    List<ShowSeat> lockSeats(Long showId, List<Long> showSeatIds, Long userId);
    void releaseSeatLocks(List<Long> showSeatIds);
    void cleanExpiredSeatLocks();
}
