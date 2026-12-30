package com.ciniticket.service.impl;

import com.ciniticket.dto.DashboardStatsDto;
import com.ciniticket.dto.FinancialReportDto;
import com.ciniticket.entity.Booking;
import com.ciniticket.enums.BookingStatus;
import com.ciniticket.enums.PaymentStatus;
import com.ciniticket.enums.VendorStatus;
import com.ciniticket.repository.*;
import com.ciniticket.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private static final BigDecimal THEATRE_PCT = new BigDecimal("60.00");
    private static final BigDecimal MOVIE_ADMIN_PCT = new BigDecimal("40.00");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private TheatreRepository theatreRepository;

    @Autowired
    private ScreenRepository screenRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Override
    public DashboardStatsDto getAdminDashboardStats() {
        return DashboardStatsDto.builder()
                .totalUsers(userRepository.count())
                .totalVendors(vendorRepository.count())
                .pendingVendors(vendorRepository.countByApprovalStatus(VendorStatus.PENDING))
                .totalMovies(movieRepository.count())
                .totalTheatres(theatreRepository.count())
                .totalScreens(screenRepository.count())
                .totalShows(showRepository.count())
                .totalBookings(bookingRepository.count())
                .confirmedBookings(bookingRepository.countByBookingStatus(BookingStatus.CONFIRMED))
                .cancelledBookings(bookingRepository.countByBookingStatus(BookingStatus.CANCELLED))
                .totalRevenue(bookingRepository.sumTotalSystemRevenue())
                .totalTicketsSold(bookingRepository.sumTotalTicketsSold())
                .build();
    }

    @Override
    public DashboardStatsDto getVendorDashboardStats(Long vendorId) {
        return DashboardStatsDto.builder()
                .vendorTheatres(theatreRepository.countByVendorId(vendorId))
                .vendorScreens(screenRepository.countByTheatreVendorId(vendorId))
                .vendorTodaysShows(showRepository.findTodaysShowsByVendor(vendorId).size())
                .vendorTodaysBookings(bookingRepository.countTodaysConfirmedBookingsByVendor(vendorId))
                .vendorTicketsSold(bookingRepository.sumTicketsSoldByVendor(vendorId))
                .vendorRevenue(bookingRepository.sumRevenueByVendor(vendorId))
                .build();
    }

    @Override
    public FinancialReportDto getAdminFinancialReport(LocalDate startDate, LocalDate endDate) {
        List<Booking> bookings = bookingRepository.findAllByOrderByBookingDateDesc();
        return buildReport(bookings, startDate, endDate);
    }

    @Override
    public FinancialReportDto getVendorFinancialReport(Long vendorId, LocalDate startDate, LocalDate endDate) {
        List<Booking> bookings = bookingRepository.findByShowTheatreVendorIdOrderByBookingDateDesc(vendorId);
        return buildReport(bookings, startDate, endDate);
    }

    @Override
    public String exportFinancialReportCsv(Long vendorId, LocalDate startDate, LocalDate endDate) {
        FinancialReportDto report = (vendorId != null)
                ? getVendorFinancialReport(vendorId, startDate, endDate)
                : getAdminFinancialReport(startDate, endDate);

        StringBuilder sb = new StringBuilder();
        sb.append("Booking Ref,Date Time,Movie,Theatre,City,Seats,Gross Amount,Theatre Share (60%),Movie/Admin Share (40%),Booking Status,Payment Status\n");
        for (FinancialReportDto.BookingRow row : report.getTransactions()) {
            sb.append(csv(row.getBookingNumber())).append(',')
              .append(csv(String.valueOf(row.getBookingTime()))).append(',')
              .append(csv(row.getMovieTitle())).append(',')
              .append(csv(row.getTheatreName())).append(',')
              .append(csv(row.getCityName())).append(',')
              .append(row.getTotalSeats()).append(',')
              .append(row.getTotalAmount()).append(',')
              .append(row.getTheatreShare60()).append(',')
              .append(row.getMovieAdminShare40()).append(',')
              .append(row.getBookingStatus()).append(',')
              .append(row.getPaymentStatus()).append('\n');
        }
        return sb.toString();
    }

    private FinancialReportDto buildReport(List<Booking> source, LocalDate startDate, LocalDate endDate) {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);

        long confirmedCount = 0;
        long cancelledCount = 0;
        long ticketsSold = 0;
        BigDecimal grossRevenue = BigDecimal.ZERO;
        BigDecimal refundedAmount = BigDecimal.ZERO;
        BigDecimal todayRev = BigDecimal.ZERO;
        BigDecimal monthRev = BigDecimal.ZERO;

        Map<String, BreakdownAcc> theatreMap = new LinkedHashMap<>();
        Map<String, BreakdownAcc> movieMap = new LinkedHashMap<>();
        List<FinancialReportDto.BookingRow> txns = new ArrayList<>();

        for (Booking b : source) {
            LocalDate bDate = b.getBookingDate().toLocalDate();
            if (startDate != null && bDate.isBefore(startDate)) continue;
            if (endDate != null && bDate.isAfter(endDate)) continue;

            BigDecimal amount = safe(b.getTotalAmount());
            BigDecimal rowTheatre = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            BigDecimal rowMovie = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

            if (b.getBookingStatus() == BookingStatus.CONFIRMED) {
                confirmedCount++;
                int seats = b.getTotalSeats() != null ? b.getTotalSeats() : 0;
                ticketsSold += seats;
                grossRevenue = grossRevenue.add(amount);

                rowTheatre = calcTheatreShare(amount);
                rowMovie = amount.subtract(rowTheatre).setScale(2, RoundingMode.HALF_UP);

                if (bDate.equals(today)) todayRev = todayRev.add(amount);
                if (!bDate.isBefore(monthStart) && !bDate.isAfter(today)) monthRev = monthRev.add(amount);

                String tKey = b.getShow().getTheatre().getTheatreName();
                String tSub = b.getShow().getTheatre().getCity().getCityName()
                        + " • " + b.getShow().getTheatre().getVendor().getBusinessName();
                theatreMap.computeIfAbsent(tKey, k -> new BreakdownAcc(tKey, tSub)).add(seats, amount);

                String mKey = b.getShow().getMovie().getTitle();
                String mSub = b.getShow().getMovie().getLanguage().getLanguageName();
                movieMap.computeIfAbsent(mKey, k -> new BreakdownAcc(mKey, mSub)).add(seats, amount);
            } else if (b.getBookingStatus() == BookingStatus.CANCELLED || b.getPaymentStatus() == PaymentStatus.REFUNDED) {
                cancelledCount++;
                refundedAmount = refundedAmount.add(amount);
            }

            txns.add(FinancialReportDto.BookingRow.builder()
                    .bookingNumber(b.getBookingNumber())
                    .bookingTime(b.getBookingDate())
                    .movieTitle(b.getShow().getMovie().getTitle())
                    .theatreName(b.getShow().getTheatre().getTheatreName())
                    .cityName(b.getShow().getTheatre().getCity().getCityName())
                    .totalSeats(b.getTotalSeats())
                    .totalAmount(amount)
                    .theatreShare60(rowTheatre)
                    .movieAdminShare40(rowMovie)
                    .bookingStatus(b.getBookingStatus())
                    .paymentStatus(b.getPaymentStatus())
                    .build());
        }

        BigDecimal totalTheatre = calcTheatreShare(grossRevenue);
        BigDecimal totalMovie = grossRevenue.subtract(totalTheatre).setScale(2, RoundingMode.HALF_UP);
        BigDecimal todayTheatre = calcTheatreShare(todayRev);
        BigDecimal todayMovie = todayRev.subtract(todayTheatre).setScale(2, RoundingMode.HALF_UP);
        BigDecimal monthTheatre = calcTheatreShare(monthRev);
        BigDecimal monthMovie = monthRev.subtract(monthTheatre).setScale(2, RoundingMode.HALF_UP);

        return FinancialReportDto.builder()
                .theatrePercentage(THEATRE_PCT)
                .movieAdminPercentage(MOVIE_ADMIN_PCT)
                .confirmedBookingsCount(confirmedCount)
                .cancelledBookingsCount(cancelledCount)
                .totalTicketsSold(ticketsSold)
                .grossRevenue(grossRevenue.setScale(2, RoundingMode.HALF_UP))
                .refundedAmount(refundedAmount.setScale(2, RoundingMode.HALF_UP))
                .theatreShareAmount(totalTheatre)
                .movieAdminShareAmount(totalMovie)
                .todayRevenue(todayRev.setScale(2, RoundingMode.HALF_UP))
                .todayTheatreShare(todayTheatre)
                .todayMovieShare(todayMovie)
                .monthlyRevenue(monthRev.setScale(2, RoundingMode.HALF_UP))
                .monthlyTheatreShare(monthTheatre)
                .monthlyMovieShare(monthMovie)
                .theatreBreakdown(toBreakdownRows(theatreMap.values()))
                .movieBreakdown(toBreakdownRows(movieMap.values()))
                .transactions(txns)
                .build();
    }

    private List<FinancialReportDto.BreakdownRow> toBreakdownRows(Collection<BreakdownAcc> accs) {
        return accs.stream()
                .sorted(Comparator.comparing((BreakdownAcc a) -> a.gross).reversed())
                .map(a -> {
                    BigDecimal tShare = calcTheatreShare(a.gross);
                    BigDecimal mShare = a.gross.subtract(tShare).setScale(2, RoundingMode.HALF_UP);
                    return FinancialReportDto.BreakdownRow.builder()
                            .title(a.title)
                            .subtitle(a.subtitle)
                            .bookingCount(a.count)
                            .ticketsSold(a.tickets)
                            .grossRevenue(a.gross.setScale(2, RoundingMode.HALF_UP))
                            .theatreShare60(tShare)
                            .movieAdminShare40(mShare)
                            .build();
                })
                .toList();
    }

    private BigDecimal calcTheatreShare(BigDecimal gross) {
        return safe(gross).multiply(THEATRE_PCT).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal safe(BigDecimal v) {
        return (v != null ? v : BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    private String csv(String s) {
        if (s == null) return "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private static class BreakdownAcc {
        final String title;
        final String subtitle;
        long count = 0;
        long tickets = 0;
        BigDecimal gross = BigDecimal.ZERO;

        BreakdownAcc(String title, String subtitle) {
            this.title = title;
            this.subtitle = subtitle;
        }

        void add(int seats, BigDecimal amt) {
            this.count++;
            this.tickets += seats;
            this.gross = this.gross.add(amt);
        }
    }
}
