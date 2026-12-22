package edu.sst.peertutoringexchange.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Shared validation and normalization helpers for service-layer DTO handling.
 */
final class ServiceSupport {

    private ServiceSupport() {
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    static List<String> normalizeTags(List<String> rawTags) {
        if (rawTags == null || rawTags.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tags must contain at least one value");
        }

        List<String> normalized = new ArrayList<>();
        Set<String> seenLower = new LinkedHashSet<>();
        for (String raw : rawTags) {
            String trimmed = requireNonBlank(raw, "tag");
            if (trimmed.length() > 50) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each tag must be at most 50 characters");
            }
            String lower = trimmed.toLowerCase(Locale.ROOT);
            if (seenLower.add(lower)) {
                normalized.add(trimmed);
            }
        }
        return normalized;
    }
}
