package com.ciniticket.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Ensures schema stays compatible (Oracle dictionary checks are skipped on PostgreSQL/H2) with per-screen seat categories
 * even when Hibernate ddl-auto=update cannot drop legacy unique constraints.
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class SchemaMigrationRunner implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        dropLegacySeatCategoryUniqueConstraint();
        ensureShowSeatStatusAllowsBlocked();
        syncUpcomingShowSeatPricesOnStartup();
    }

    private void syncUpcomingShowSeatPricesOnStartup() {
        try {
            int updated = jdbcTemplate.update("""
                    UPDATE SHOW_SEATS ss
                    SET ss.price = (
                        SELECT sc.default_price
                        FROM SEATS s
                        JOIN SEAT_CATEGORIES sc ON s.category_id = sc.category_id
                        WHERE s.seat_id = ss.seat_id
                    )
                    WHERE ss.show_id IN (
                        SELECT sh.show_id
                        FROM SHOWS sh
                        WHERE sh.is_active = TRUE
                          AND sh.start_time >= CURRENT_TIMESTAMP
                    )
                      AND ss.seat_status IN ('AVAILABLE', 'BLOCKED')
                      AND ss.price <> (
                        SELECT sc.default_price
                        FROM SEATS s
                        JOIN SEAT_CATEGORIES sc ON s.category_id = sc.category_id
                        WHERE s.seat_id = ss.seat_id
                    )
                    """);
            if (updated > 0) {
                log.info("Synced {} unbooked ShowSeat price(s) on upcoming active shows to match current screen categories.", updated);
            }
        } catch (Exception ex) {
            log.warn("Upcoming ShowSeat price sync skipped: {}", ex.getMessage());
        }
    }

    private void ensureShowSeatStatusAllowsBlocked() {
        try {
            String sql = """
                    SELECT uc.constraint_name, uc.search_condition
                    FROM user_constraints uc
                    JOIN user_cons_columns ucc ON uc.constraint_name = ucc.constraint_name
                    WHERE uc.table_name = 'SHOW_SEATS'
                      AND uc.constraint_type = 'C'
                      AND ucc.column_name = 'SEAT_STATUS'
                    """;
            List<String[]> rows = jdbcTemplate.query(sql, (rs, rowNum) ->
                    new String[]{rs.getString("constraint_name"), rs.getString("search_condition")});

            boolean needsAdd = false;
            boolean alreadySupportsBlocked = false;
            for (String[] row : rows) {
                String name = row[0];
                String cond = row[1] != null ? row[1].toUpperCase() : "";
                if (cond.contains("IS NOT NULL")) {
                    continue;
                }
                if (cond.contains("'BLOCKED'")) {
                    alreadySupportsBlocked = true;
                    continue;
                }
                if (name != null && name.matches("^[A-Za-z0-9_$#]+$")) {
                    jdbcTemplate.execute("ALTER TABLE SHOW_SEATS DROP CONSTRAINT " + name);
                    log.info("Dropped legacy SHOW_SEATS seat_status check constraint: {}", name);
                    needsAdd = true;
                }
            }

            if (needsAdd && !alreadySupportsBlocked) {
                jdbcTemplate.execute(
                        "ALTER TABLE SHOW_SEATS ADD CONSTRAINT CHK_SHOW_SEATS_STATUS " +
                        "CHECK (seat_status IN ('AVAILABLE','LOCKED','BOOKED','BLOCKED'))");
                log.info("Added CHK_SHOW_SEATS_STATUS allowing BLOCKED status.");
            }
        } catch (Exception ex) {
            log.warn("Schema migration check for SHOW_SEATS skipped: {}", ex.getMessage());
        }
    }

    private void dropLegacySeatCategoryUniqueConstraint() {
        try {
            String sql = """
                    SELECT uc.constraint_name
                    FROM user_constraints uc
                    WHERE uc.table_name = 'SEAT_CATEGORIES'
                      AND uc.constraint_type = 'U'
                      AND NOT EXISTS (
                          SELECT 1 FROM user_cons_columns ucc
                          WHERE ucc.constraint_name = uc.constraint_name
                            AND ucc.column_name = 'SCREEN_ID'
                      )
                    """;
            List<String> legacyConstraints = jdbcTemplate.queryForList(sql, String.class);
            for (String constraintName : legacyConstraints) {
                if (constraintName != null && constraintName.matches("^[A-Za-z0-9_$#]+$")) {
                    jdbcTemplate.execute("ALTER TABLE SEAT_CATEGORIES DROP CONSTRAINT " + constraintName);
                    log.info("Dropped legacy SEAT_CATEGORIES unique constraint: {}", constraintName);
                }
            }
        } catch (Exception ex) {
            log.warn("Schema migration check for SEAT_CATEGORIES skipped: {}", ex.getMessage());
        }
    }
}
