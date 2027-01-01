package com.ciniticket.util;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * In-memory pagination for lists that services already return in full.
 * Page numbers are 0-based (same as the bookings pages); out-of-range
 * pages are clamped to the last page so stale links never show an
 * empty list when results exist.
 */
public final class PaginationUtil {

    private PaginationUtil() {
    }

    public static <T> Page<T> paginate(List<T> all, int page, int size) {
        List<T> safe = (all != null) ? all : List.of();
        int totalPages = Math.max(1, (int) Math.ceil((double) safe.size() / size));
        int clamped = Math.min(Math.max(page, 0), totalPages - 1);
        int from = Math.min(clamped * size, safe.size());
        int to = Math.min(from + size, safe.size());
        return new PageImpl<>(safe.subList(from, to), PageRequest.of(clamped, size), safe.size());
    }

    /** URL-encoded query string (without '?') for the non-null entries, to preserve filters in page links. */
    public static String queryString(Map<String, ?> params) {
        StringBuilder sb = new StringBuilder();
        params.forEach((key, value) -> {
            if (value != null && !value.toString().isBlank()) {
                if (!sb.isEmpty()) {
                    sb.append('&');
                }
                sb.append(URLEncoder.encode(key, StandardCharsets.UTF_8))
                        .append('=')
                        .append(URLEncoder.encode(value.toString(), StandardCharsets.UTF_8));
            }
        });
        return sb.toString();
    }
}
