package com.ciniticket.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * Quick period filters for booking lists. A named period (today / week /
 * month) overrides the manual from-to dates; "all" keeps the manual dates.
 */
public final class BookingPeriodUtil {

    private BookingPeriodUtil() {
    }

    public static String normalize(String period) {
        if (period == null) return "all";
        String p = period.trim().toLowerCase();
        return switch (p) {
            case "today", "week", "month" -> p;
            default -> "all";
        };
    }

    /** Returns {startDate, endDate} (inclusive) to filter booked-on dates by. */
    public static LocalDate[] resolve(String period, LocalDate startDate, LocalDate endDate) {
        LocalDate today = LocalDate.now();
        return switch (normalize(period)) {
            case "today" -> new LocalDate[]{today, today};
            case "week" -> new LocalDate[]{
                    today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),
                    today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))};
            case "month" -> new LocalDate[]{
                    today.withDayOfMonth(1),
                    today.with(TemporalAdjusters.lastDayOfMonth())};
            default -> new LocalDate[]{startDate, endDate};
        };
    }
}
