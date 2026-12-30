package com.ciniticket.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class BookingNumberUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    public static String generateBookingNumber() {
        String datePart = LocalDateTime.now().format(DATE_FORMATTER);
        int randomNum = ThreadLocalRandom.current().nextInt(100000, 999999);
        return "CINI-BK-" + datePart + "-" + randomNum;
    }

    public static String generateTransactionId() {
        String datePart = LocalDateTime.now().format(DATE_FORMATTER);
        int randomNum = ThreadLocalRandom.current().nextInt(100000, 999999);
        return "CINI-TXN-" + datePart + "-" + randomNum;
    }

    public static String generateTicketCode() {
        return "TKT-" + UUID.randomUUID().toString();
    }
}
