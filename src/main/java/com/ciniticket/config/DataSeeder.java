package com.ciniticket.config;

import com.ciniticket.entity.*;
import com.ciniticket.enums.*;
import com.ciniticket.repository.*;
import com.ciniticket.util.PasswordEncoderUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final VendorRepository vendorRepository;
    private final CityRepository cityRepository;
    private final GenreRepository genreRepository;
    private final LanguageRepository languageRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final SeatCategoryRepository seatCategoryRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final PaymentRepository paymentRepository;
    private final TicketRepository ticketRepository;

    @Value("${app.demo-password:}")
    private String demoPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            log.info("Database already contains data. Skipping DataSeeder.");
            return;
        }

        log.info("Seeding initial demo data for Cini Ticket via JPA DataSeeder...");

        // 1. Roles
        Role adminRole = roleRepository.save(Role.builder().name(RoleName.ROLE_ADMIN).build());
        Role vendorRole = roleRepository.save(Role.builder().name(RoleName.ROLE_VENDOR).build());
        Role userRole = roleRepository.save(Role.builder().name(RoleName.ROLE_USER).build());

        String defaultPassHash = PasswordEncoderUtil.encode(
                demoPassword == null || demoPassword.isBlank()
                        ? java.util.UUID.randomUUID().toString()
                        : demoPassword);

        // 2. Users
        User adminUser = userRepository.save(User.builder()
                .fullName("System Administrator")
                .email("admin@ciniticket.com")
                .passwordHash(defaultPassHash)
                .phoneNumber("9876543210")
                .cityName("Hyderabad")
                .active(true)
                .blocked(false)
                .roles(Set.of(adminRole))
                .build());

        User pvrUser = userRepository.save(User.builder()
                .fullName("PVR Cinemas Manager")
                .email("pvr.vendor@ciniticket.com")
                .passwordHash(defaultPassHash)
                .phoneNumber("9876543211")
                .cityName("Hyderabad")
                .active(true)
                .blocked(false)
                .roles(Set.of(vendorRole))
                .build());

        User inoxUser = userRepository.save(User.builder()
                .fullName("INOX Multiplex Manager")
                .email("inox.vendor@ciniticket.com")
                .passwordHash(defaultPassHash)
                .phoneNumber("9876543212")
                .cityName("Bangalore")
                .active(true)
                .blocked(false)
                .roles(Set.of(vendorRole))
                .build());

        User pendingVendorUser = userRepository.save(User.builder()
                .fullName("Pending Cinema Owner")
                .email("new.vendor@ciniticket.com")
                .passwordHash(defaultPassHash)
                .phoneNumber("9876543213")
                .cityName("Chennai")
                .active(true)
                .blocked(false)
                .roles(Set.of(vendorRole))
                .build());

        User customerRahul = userRepository.save(User.builder()
                .fullName("Rahul Sharma")
                .email("rahul@gmail.com")
                .passwordHash(defaultPassHash)
                .phoneNumber("9876543214")
                .cityName("Hyderabad")
                .active(true)
                .blocked(false)
                .roles(Set.of(userRole))
                .build());

        User customerSneha = userRepository.save(User.builder()
                .fullName("Sneha Patel")
                .email("sneha@gmail.com")
                .passwordHash(defaultPassHash)
                .phoneNumber("9876543215")
                .cityName("Bangalore")
                .active(true)
                .blocked(false)
                .roles(Set.of(userRole))
                .build());

        // 3. Vendors
        Vendor pvrVendor = vendorRepository.save(Vendor.builder()
                .user(pvrUser)
                .businessName("PVR INOX Limited")
                .businessRegistrationNo("CIN-L92100MH1995PLC091722")
                .contactPersonPhone("9876543211")
                .businessAddress("Next Galleria Mall, Panjagutta, Hyderabad")
                .approvalStatus(VendorStatus.APPROVED)
                .adminRemarks("Verified business documents.")
                .build());

        Vendor cinepolisVendor = vendorRepository.save(Vendor.builder()
                .user(inoxUser)
                .businessName("Cinepolis India Pvt Ltd")
                .businessRegistrationNo("CIN-U92100DL2007PTC168341")
                .contactPersonPhone("9876543212")
                .businessAddress("Forum Mall, Koramangala, Bangalore")
                .approvalStatus(VendorStatus.APPROVED)
                .adminRemarks("Verified business license.")
                .build());

        vendorRepository.save(Vendor.builder()
                .user(pendingVendorUser)
                .businessName("Royal Cinemas Chennai")
                .businessRegistrationNo("CIN-U92100TN2022PTC123456")
                .contactPersonPhone("9876543213")
                .businessAddress("Anna Nagar, Chennai")
                .approvalStatus(VendorStatus.PENDING)
                .adminRemarks("Awaiting tax clearance document.")
                .build());

        // 4. Cities
        City hyd = cityRepository.save(City.builder().cityName("Hyderabad").stateName("Telangana").active(true).build());
        City blr = cityRepository.save(City.builder().cityName("Bangalore").stateName("Karnataka").active(true).build());
        City chn = cityRepository.save(City.builder().cityName("Chennai").stateName("Tamil Nadu").active(true).build());
        City mum = cityRepository.save(City.builder().cityName("Mumbai").stateName("Maharashtra").active(true).build());
        City del = cityRepository.save(City.builder().cityName("Delhi-NCR").stateName("Delhi").active(true).build());

        // 5. Genres
        Genre action = genreRepository.save(Genre.builder().genreName("Action").build());
        Genre scifi = genreRepository.save(Genre.builder().genreName("Sci-Fi").build());
        Genre drama = genreRepository.save(Genre.builder().genreName("Drama").build());
        Genre thriller = genreRepository.save(Genre.builder().genreName("Thriller").build());
        Genre comedy = genreRepository.save(Genre.builder().genreName("Comedy").build());
        Genre romance = genreRepository.save(Genre.builder().genreName("Romance").build());

        // 6. Languages
        Language telugu = languageRepository.save(Language.builder().languageName("Telugu").build());
        Language hindi = languageRepository.save(Language.builder().languageName("Hindi").build());
        Language english = languageRepository.save(Language.builder().languageName("English").build());
        Language tamil = languageRepository.save(Language.builder().languageName("Tamil").build());
        Language kannada = languageRepository.save(Language.builder().languageName("Kannada").build());
        Language malayalam = languageRepository.save(Language.builder().languageName("Malayalam").build());

        // 7. Movies
        Movie kalki = movieRepository.save(Movie.builder()
                .title("Kalki 2898 AD")
                .description("A modern-day avatar of Vishnu descends to earth to protect the world from evil forces in a dystopian post-apocalyptic future.")
                .durationMinutes(181)
                .releaseDate(LocalDate.of(2024, 6, 27))
                .language(telugu)
                .certificate("UA")
                .posterUrl("https://images.unsplash.com/photo-1536440136628-849c177e76a1?auto=format&fit=crop&w=600&q=80")
                .trailerUrl("https://www.youtube.com/watch?v=kQDd1AhGIHk")
                .director("Nag Ashwin")
                .castMembers("Prabhas, Amitabh Bachchan, Kamal Haasan, Deepika Padukone")
                .status(MovieStatus.NOW_SHOWING)
                .genres(Set.of(action, scifi))
                .build());

        Movie devara = movieRepository.save(Movie.builder()
                .title("Devara: Part 1")
                .description("An epic action saga set against coastal lands tracing an unforgiving chieftain fighting for his people's freedom.")
                .durationMinutes(178)
                .releaseDate(LocalDate.of(2024, 9, 27))
                .language(telugu)
                .certificate("UA")
                .posterUrl("https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=600&q=80")
                .trailerUrl("https://www.youtube.com/watch?v=kQDd1AhGIHk")
                .director("Koratala Siva")
                .castMembers("NTR Jr, Janhvi Kapoor, Saif Ali Khan")
                .status(MovieStatus.NOW_SHOWING)
                .genres(Set.of(action, drama))
                .build());

        Movie inception = movieRepository.save(Movie.builder()
                .title("Inception: Re-Release")
                .description("A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.")
                .durationMinutes(148)
                .releaseDate(LocalDate.of(2024, 8, 15))
                .language(english)
                .certificate("UA")
                .posterUrl("https://images.unsplash.com/photo-1478720568477-152d9b164e26?auto=format&fit=crop&w=600&q=80")
                .trailerUrl("https://www.youtube.com/watch?v=YoHD9XEInc0")
                .director("Christopher Nolan")
                .castMembers("Leonardo DiCaprio, Joseph Gordon-Levitt, Elliot Page")
                .status(MovieStatus.NOW_SHOWING)
                .genres(Set.of(scifi, thriller))
                .build());

        Movie pushpa2 = movieRepository.save(Movie.builder()
                .title("Pushpa 2: The Rule")
                .description("Pushpa Raj continues to rule the red sanders smuggling syndicate while facing fierce adversaries and law enforcement.")
                .durationMinutes(175)
                .releaseDate(LocalDate.of(2024, 12, 6))
                .language(telugu)
                .certificate("UA")
                .posterUrl("https://images.unsplash.com/photo-1518676599649-7c7e30a5f663?auto=format&fit=crop&w=600&q=80")
                .director("Sukumar")
                .castMembers("Allu Arjun, Rashmika Mandanna, Fahadh Faasil")
                .status(MovieStatus.UPCOMING)
                .genres(Set.of(action, thriller))
                .build());

        // 8. Theatres
        Theatre theatre1 = theatreRepository.save(Theatre.builder()
                .theatreName("PVR: Next Galleria Mall, Panjagutta")
                .vendor(pvrVendor)
                .city(hyd)
                .addressLine("Next Galleria Mall, Nagarjuna Circle, Panjagutta")
                .stateName("Telangana")
                .pincode("500082")
                .contactPhone("040-67890123")
                .active(true)
                .build());

        Theatre theatre2 = theatreRepository.save(Theatre.builder()
                .theatreName("PVR: Forum Sujana Mall, Kukatpally")
                .vendor(pvrVendor)
                .city(hyd)
                .addressLine("Forum Sujana Mall, KPHB Phase 9, Kukatpally")
                .stateName("Telangana")
                .pincode("500072")
                .contactPhone("040-67890124")
                .active(true)
                .build());

        Theatre theatre3 = theatreRepository.save(Theatre.builder()
                .theatreName("Cinepolis: Forum Mall, Koramangala")
                .vendor(cinepolisVendor)
                .city(blr)
                .addressLine("The Forum Mall, Hosur Road, Koramangala")
                .stateName("Karnataka")
                .pincode("560095")
                .contactPhone("080-67890125")
                .active(true)
                .build());

        // 9. Categories for Theatre 1
        SeatCategory silverCat = seatCategoryRepository.save(SeatCategory.builder().theatre(theatre1).categoryName("Silver").defaultPrice(new BigDecimal("150.00")).displayOrder(1).colorCode("#94a3b8").build());
        SeatCategory goldCat = seatCategoryRepository.save(SeatCategory.builder().theatre(theatre1).categoryName("Gold").defaultPrice(new BigDecimal("220.00")).displayOrder(2).colorCode("#f59e0b").build());
        SeatCategory platinumCat = seatCategoryRepository.save(SeatCategory.builder().theatre(theatre1).categoryName("Platinum").defaultPrice(new BigDecimal("320.00")).displayOrder(3).colorCode("#6366f1").build());
        SeatCategory reclinerCat = seatCategoryRepository.save(SeatCategory.builder().theatre(theatre1).categoryName("Recliner").defaultPrice(new BigDecimal("450.00")).displayOrder(4).colorCode("#ec4899").build());

        // Categories for Theatre 2 & 3
        seatCategoryRepository.save(SeatCategory.builder().theatre(theatre2).categoryName("Silver").defaultPrice(new BigDecimal("140.00")).displayOrder(1).colorCode("#94a3b8").build());
        seatCategoryRepository.save(SeatCategory.builder().theatre(theatre2).categoryName("Gold").defaultPrice(new BigDecimal("200.00")).displayOrder(2).colorCode("#f59e0b").build());
        seatCategoryRepository.save(SeatCategory.builder().theatre(theatre2).categoryName("Platinum").defaultPrice(new BigDecimal("300.00")).displayOrder(3).colorCode("#6366f1").build());

        seatCategoryRepository.save(SeatCategory.builder().theatre(theatre3).categoryName("Gold").defaultPrice(new BigDecimal("250.00")).displayOrder(1).colorCode("#f59e0b").build());
        seatCategoryRepository.save(SeatCategory.builder().theatre(theatre3).categoryName("Platinum").defaultPrice(new BigDecimal("350.00")).displayOrder(2).colorCode("#6366f1").build());
        seatCategoryRepository.save(SeatCategory.builder().theatre(theatre3).categoryName("Recliner").defaultPrice(new BigDecimal("500.00")).displayOrder(3).colorCode("#ec4899").build());

        // 10. Screens
        Screen screen1 = screenRepository.save(Screen.builder()
                .theatre(theatre1)
                .screenName("Audi 1 (Dolby Atmos 4K)")
                .totalRows(6)
                .totalColumns(8)
                .totalSeats(48)
                .screenType(ScreenType.IMAX)
                .active(true)
                .build());

        screenRepository.save(Screen.builder()
                .theatre(theatre1)
                .screenName("Audi 2 (3D Laser)")
                .totalRows(5)
                .totalColumns(8)
                .totalSeats(40)
                .screenType(ScreenType.STANDARD_3D)
                .active(true)
                .build());

        screenRepository.save(Screen.builder()
                .theatre(theatre3)
                .screenName("Screen 1 (4DX)")
                .totalRows(5)
                .totalColumns(6)
                .totalSeats(30)
                .screenType(ScreenType.FOUR_DX)
                .active(true)
                .build());

        // 11. Physical Seats for Screen 1 (48 Seats: Rows A..F, Cols 1..8)
        List<Seat> screen1Seats = new ArrayList<>();
        char[] rowLabels = {'A', 'B', 'C', 'D', 'E', 'F'};

        for (char row : rowLabels) {
            SeatCategory cat;
            if (row == 'A' || row == 'B') cat = silverCat;
            else if (row == 'C' || row == 'D') cat = goldCat;
            else if (row == 'E') cat = platinumCat;
            else cat = reclinerCat;

            for (int col = 1; col <= 8; col++) {
                Seat seat = Seat.builder()
                        .screen(screen1)
                        .category(cat)
                        .rowLabel(String.valueOf(row))
                        .columnNumber(col)
                        .seatNumber(row + "" + col)
                        .active(true)
                        .build();
                screen1Seats.add(seatRepository.save(seat));
            }
        }

        // 12. Shows for Screen 1
        LocalDate today = LocalDate.now();
        Show show1 = showRepository.save(Show.builder()
                .movie(kalki)
                .theatre(theatre1)
                .screen(screen1)
                .showDate(today)
                .startTime(LocalDateTime.of(today, LocalTime.of(10, 0)))
                .endTime(LocalDateTime.of(today, LocalTime.of(13, 15)))
                .active(true)
                .build());

        showRepository.save(Show.builder()
                .movie(kalki)
                .theatre(theatre1)
                .screen(screen1)
                .showDate(today)
                .startTime(LocalDateTime.of(today, LocalTime.of(14, 30)))
                .endTime(LocalDateTime.of(today, LocalTime.of(17, 45)))
                .active(true)
                .build());

        showRepository.save(Show.builder()
                .movie(kalki)
                .theatre(theatre1)
                .screen(screen1)
                .showDate(today)
                .startTime(LocalDateTime.of(today, LocalTime.of(19, 0)))
                .endTime(LocalDateTime.of(today, LocalTime.of(22, 15)))
                .active(true)
                .build());

        showRepository.save(Show.builder()
                .movie(devara)
                .theatre(theatre1)
                .screen(screen1)
                .showDate(today.plusDays(1))
                .startTime(LocalDateTime.of(today.plusDays(1), LocalTime.of(11, 0)))
                .endTime(LocalDateTime.of(today.plusDays(1), LocalTime.of(14, 15)))
                .active(true)
                .build());

        // 13. Provision ShowSeats for Show 1
        List<ShowSeat> show1Seats = new ArrayList<>();
        ShowSeat bookedSeat1 = null;
        ShowSeat bookedSeat2 = null;

        for (Seat seat : screen1Seats) {
            boolean isDemoBooked = "C3".equals(seat.getSeatNumber()) || "C4".equals(seat.getSeatNumber());
            ShowSeat ss = ShowSeat.builder()
                    .show(show1)
                    .seat(seat)
                    .price(seat.getCategory().getDefaultPrice())
                    .seatStatus(isDemoBooked ? SeatStatus.BOOKED : SeatStatus.AVAILABLE)
                    .version(0L)
                    .build();
            ShowSeat saved = showSeatRepository.save(ss);
            show1Seats.add(saved);

            if ("C3".equals(seat.getSeatNumber())) bookedSeat1 = saved;
            if ("C4".equals(seat.getSeatNumber())) bookedSeat2 = saved;
        }

        // 14. Demo Booking & Ticket for Rahul Sharma
        if (bookedSeat1 != null && bookedSeat2 != null) {
            Booking demoBooking = bookingRepository.save(Booking.builder()
                    .bookingNumber("CINI-BK-20260831-1001")
                    .user(customerRahul)
                    .show(show1)
                    .bookingDate(LocalDateTime.now())
                    .totalSeats(2)
                    .totalAmount(new BigDecimal("440.00"))
                    .bookingStatus(BookingStatus.CONFIRMED)
                    .paymentStatus(PaymentStatus.SUCCESS)
                    .build());

            bookingSeatRepository.save(BookingSeat.builder()
                    .booking(demoBooking)
                    .showSeat(bookedSeat1)
                    .seatNumber("C3")
                    .categoryName("Gold")
                    .priceCharged(new BigDecimal("220.00"))
                    .build());

            bookingSeatRepository.save(BookingSeat.builder()
                    .booking(demoBooking)
                    .showSeat(bookedSeat2)
                    .seatNumber("C4")
                    .categoryName("Gold")
                    .priceCharged(new BigDecimal("220.00"))
                    .build());

            paymentRepository.save(Payment.builder()
                    .booking(demoBooking)
                    .transactionId("CINI-TXN-20260831-998877")
                    .amount(new BigDecimal("440.00"))
                    .paymentMethod(PaymentMethod.UPI)
                    .paymentStatus(PaymentStatus.SUCCESS)
                    .paymentDate(LocalDateTime.now())
                    .build());

            ticketRepository.save(Ticket.builder()
                    .booking(demoBooking)
                    .ticketCode("TKT-8f9d12a4-b56e-4c78-9123-abc123456789")
                    .qrPayload("CINI-BK-20260831-1001|KALKI 2898 AD|PVR PANJAGUTTA|AUDI 1|C3,C4|CONFIRMED")
                    .verified(false)
                    .build());
        }

        log.info("DataSeeder completed successfully!");
    }
}
