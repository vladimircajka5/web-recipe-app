package com.cajkaisinovi.recipes.service.geocoding.impl;

import com.cajkaisinovi.recipes.exception.GeocodingProviderException;
import com.cajkaisinovi.recipes.service.geocoding.GeocodingResult;
import com.cajkaisinovi.recipes.service.geocoding.ILocationGeocodingService;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Service
@ConditionalOnProperty(
        name = "app.geocoding.provider",
        havingValue = "nominatim"
)
public class NominatimLocationGeocodingServiceImpl
        implements ILocationGeocodingService {

    private static final long MIN_REQUEST_INTERVAL_NANOS =
            1_000_000_000L;

    private final RestClient restClient;

    private final Map<String, GeocodingResult> cache =
            new LinkedHashMap<>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(
                        Map.Entry<String, GeocodingResult> eldest) {
                    return size() > 1000;
                }
            };

    private long lastRequestStartedAt;
    private boolean requestStarted;

    public NominatimLocationGeocodingServiceImpl(
            @Value("${app.geocoding.nominatim-url}")
            String searchUrl,

            @Value("${app.geocoding.user-agent}")
            String userAgent) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .baseUrl(searchUrl)
                .defaultHeader(HttpHeaders.USER_AGENT, userAgent)
                .build();
    }

    @Override
    public synchronized GeocodingResult geocode(String query) {
        if (query == null || query.isBlank()) {
            return GeocodingResult.notFound();
        }

        String normalized = query.strip()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);

        GeocodingResult cached = cache.get(normalized);

        if (cached != null) {
            return cached;
        }

        GeocodingResult result = fetch(query.strip());

        cache.put(normalized, result);

        return result;
    }

    private GeocodingResult fetch(String query) {
        waitForRateLimit();

        NominatimMatch[] matches;

        try {
            matches = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("q", query)
                            .queryParam("format", "jsonv2")
                            .queryParam("limit", 2)
                            .build())
                    .retrieve()
                    .body(NominatimMatch[].class);

        } catch (RestClientException exception) {
            throw new GeocodingProviderException(
                    "The geocoding provider request failed.",
                    exception
            );
        }

        if (matches == null) {
            throw new GeocodingProviderException(
                    "The geocoding provider returned an empty response."
            );
        }

        if (matches.length == 0) {
            return GeocodingResult.notFound();
        }

        if (matches.length > 1) {
            NominatimMatch first = matches[0];
            NominatimMatch second = matches[1];

            boolean sameLocationName = first.displayName() != null
                    && first.displayName().equalsIgnoreCase(second.displayName());

            if (sameLocationName && "city".equals(first.addressType())
                    && "county".equals(second.addressType())) {
                // Keep the city coordinates.
            } else if (sameLocationName && "city".equals(second.addressType())
                    && "county".equals(first.addressType())) {
                matches[0] = second;
            } else {
                return GeocodingResult.ambiguous();
            }
        }

        try {
            BigDecimal latitude = new BigDecimal(matches[0].lat());

            BigDecimal longitude = new BigDecimal(matches[0].lon());

            if (latitude.compareTo(new BigDecimal("-90")) < 0
                    || latitude.compareTo(new BigDecimal("90")) > 0
                    || longitude.compareTo(new BigDecimal("-180")) < 0
                    || longitude.compareTo(new BigDecimal("180")) > 0) {

                throw new GeocodingProviderException(
                        "The geocoding provider returned invalid coordinates."
                );
            }

            return GeocodingResult.resolved(
                    latitude.setScale(6, RoundingMode.HALF_UP),
                    longitude.setScale(6, RoundingMode.HALF_UP),
                    matches[0].displayName()
            );

        } catch (NumberFormatException | NullPointerException exception) {
            throw new GeocodingProviderException(
                    "The geocoding provider returned invalid coordinates.",
                    exception
            );
        }
    }

    private void waitForRateLimit() {
        long now = System.nanoTime();

        if (requestStarted) {
            long elapsed = now - lastRequestStartedAt;

            long remaining = MIN_REQUEST_INTERVAL_NANOS - elapsed;

            if (remaining > 0) {
                try {
                    long millis = remaining / 1_000_000L;
                    int nanos = (int) (remaining % 1_000_000L);

                    Thread.sleep(millis, nanos);

                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();

                    throw new GeocodingProviderException(
                            "Geocoding request was interrupted.",
                            exception
                    );
                }
            }
        }

        lastRequestStartedAt = System.nanoTime();
        requestStarted = true;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record NominatimMatch(
            String lat,
            String lon,
            @JsonProperty("display_name") String displayName,
            @JsonProperty("addresstype") String addressType
    ) {
    }
}
