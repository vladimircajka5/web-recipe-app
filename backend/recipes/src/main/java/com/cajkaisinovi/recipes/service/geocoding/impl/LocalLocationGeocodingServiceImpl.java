package com.cajkaisinovi.recipes.service.geocoding.impl;

import com.cajkaisinovi.recipes.service.geocoding.GeocodingResult;
import com.cajkaisinovi.recipes.service.geocoding.ILocationGeocodingService;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;

@Service
@ConditionalOnProperty(
        prefix = "app.geocoding",
        name = "provider",
        havingValue = "local",
        matchIfMissing = true
)
public class LocalLocationGeocodingServiceImpl
        implements ILocationGeocodingService {

    private static final GeocodingResult BELGRADE = GeocodingResult.resolved(
            new BigDecimal("44.7866"),
            new BigDecimal("20.4489"),
            "Beograd, Srbija"
    );

    private static final GeocodingResult NOVI_SAD = GeocodingResult.resolved(
            new BigDecimal("45.2671"),
            new BigDecimal("19.8335"),
            "Novi Sad, Srbija"
    );

    private static final Map<String, GeocodingResult> LOCATIONS = Map.of(
            normalize("Beograd, Srbija"), BELGRADE,
            normalize("Belgrade, Serbia"), BELGRADE,
            normalize("Novi Sad, Srbija"), NOVI_SAD,
            normalize("Novi Sad, Serbia"), NOVI_SAD
    );

    private static final Map<String, GeocodingResult> TEST_LOCATIONS =
            Map.of(
                    "test region",
                    GeocodingResult.resolved(
                            new BigDecimal("10.000000"),
                            new BigDecimal("20.000000"),
                            "Test Region"
                    ),

                    "test city, test region, test country",
                    GeocodingResult.resolved(
                            new BigDecimal("10.000000"),
                            new BigDecimal("20.000000"),
                            "Test City, Test Region, Test Country"
                    )
            );

    @Override
    public GeocodingResult geocode(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Location query is required");
        }

        String normalized = normalize(query);

        return LOCATIONS.getOrDefault(
                normalized,
                TEST_LOCATIONS.getOrDefault(normalized, GeocodingResult.notFound())
        );
    }

    private static String normalize(String query) {
        return query.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }
}