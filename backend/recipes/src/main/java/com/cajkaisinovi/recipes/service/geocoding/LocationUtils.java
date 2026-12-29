package com.cajkaisinovi.recipes.service.geocoding;

import java.util.Locale;

public final class LocationUtils {

    private LocationUtils() {}


    // ===== Location normalization =====

    public static String cleanLocation(String location) {
        if (location == null || location.isBlank()) {
            return null;
        }

        return location.strip().replaceAll("\\s+", " ");
    }

    public static String normalizeLocation(String location) {
        String cleaned = cleanLocation(location);
        return cleaned == null ? "" : cleaned.toLowerCase(Locale.ROOT);
    }
}