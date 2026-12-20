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
        name = "app.geocoding.provider",
        havingValue = "local",
        matchIfMissing = true
)
public class LocalLocationGeocodingServiceImpl
        implements ILocationGeocodingService {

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
        String normalized = normalize(query);

        if ("ambiguous test place".equals(normalized)) {
            return GeocodingResult.ambiguous();
        }

        return TEST_LOCATIONS.getOrDefault(
                normalized,
                GeocodingResult.notFound()
        );
    }

    private String normalize(String query) {
        if (query == null) {
            return "";
        }

        return query.strip()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }
}