package com.ciniticket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
@EnableTransactionManagement
public class CiniTicketApplication {

    public static void main(String[] args) {
        // Show times are stored as India local time; Render servers run in UTC,
        // so pin the JVM timezone or past shows would still look bookable.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        SpringApplication.run(CiniTicketApplication.class, args);
    }
}
