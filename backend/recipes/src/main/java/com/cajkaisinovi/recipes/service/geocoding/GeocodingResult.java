package com.cajkaisinovi.recipes.service.geocoding;

import java.math.BigDecimal;

public record GeocodingResult(
        Status status,
        BigDecimal latitude,
        BigDecimal longitude,
        String displayName
) {
    public enum Status {
        RESOLVED,
        NOT_FOUND,
        AMBIGUOUS
    }

    public GeocodingResult {
        if (status == null) {
            throw new IllegalArgumentException("Geocoding status is required");
        }

        boolean hasLatitude = latitude != null;
        boolean hasLongitude = longitude != null;

        if (hasLatitude != hasLongitude || (status == Status.RESOLVED) != hasLatitude) {
            throw new IllegalArgumentException("Coordinates must be present only for a resolved location"
            );
        }
    }

    public static GeocodingResult resolved(
            BigDecimal latitude,
            BigDecimal longitude,
            String displayName) {
        return new GeocodingResult(Status.RESOLVED, latitude, longitude, displayName);
    }

    public static GeocodingResult notFound() {
        return new GeocodingResult(Status.NOT_FOUND, null, null, null);
    }

    public static GeocodingResult ambiguous() {
        return new GeocodingResult(Status.AMBIGUOUS, null, null, null);
    }
}