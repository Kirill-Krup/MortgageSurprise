package com.surprise.mortgagesurprise.service.impl;

import com.surprise.common.dto.scoring.CreditDecisionResponse;
import com.surprise.common.dto.scoring.LoanApplicationRequest;
import com.surprise.mortgagesurprise.client.CreditScoringClient;
import com.surprise.mortgagesurprise.model.entity.UserPassportData;
import com.surprise.mortgagesurprise.repository.jpa.UserPassportDataRepository;
import com.surprise.mortgagesurprise.security.jwt.JwtTokenProvider;
import com.surprise.mortgagesurprise.service.CreditScoringIntegrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreditScoringIntegrationServiceImpl implements CreditScoringIntegrationService {

    private static final Map<String, String> COUNTRY_NAME_TO_ISO = buildCountryNameMap();

    private final CreditScoringClient creditScoringClient;
    private final UserPassportDataRepository passportDataRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public CreditDecisionResponse evaluateScoring(UUID userId, String email, String role) {
        UserPassportData passportData = userId != null
                ? passportDataRepository.findByUserId(userId).orElse(null)
                : null;

        LoanApplicationRequest request = passportData != null
                ? new LoanApplicationRequest(
                        passportData.getAge(),
                        normalizeCountryCode(passportData.getCountry()),
                        passportData.getCity(),
                        passportData.getGender())
                : new LoanApplicationRequest(null, null, null, null);

        try {
            String token = jwtTokenProvider.generateAccessToken(userId, email, role);
            log.info("Sending credit scoring request for user {}: age={}, country={}, city={}, gender={}",
                    userId, request.age(), request.country(), request.city(), request.gender());
            CreditDecisionResponse decision = creditScoringClient.getCreditScore("Bearer " + token, request);
            log.info("Received credit scoring decision for user {}: approved={}, score={}, reason={}",
                    userId,
                    decision != null ? decision.approved() : null,
                    decision != null ? decision.score() : null,
                    decision != null ? decision.reason() : null);
            return decision;
        } catch (Exception e) {
            log.error("Failed to evaluate credit scoring for user {}", userId, e);
            return new CreditDecisionResponse(false, "Credit scoring service is unavailable", 0f);
        }
    }

    /**
     * Normalizes a country name (e.g. "Беларусь", "Россия") or code to an ISO-2/3 code
     * expected by credit_scoring_service ({@code @Size(min = 2, max = 3)}).
     */
    static String normalizeCountryCode(String rawCountry) {
        if (rawCountry == null || rawCountry.isBlank()) {
            return null;
        }
        String trimmed = rawCountry.trim();
        if (trimmed.matches("^[A-Za-z]{2,3}$")) {
            return trimmed.toUpperCase(Locale.ROOT);
        }
        String mapped = COUNTRY_NAME_TO_ISO.get(trimmed.toLowerCase(Locale.ROOT));
        if (mapped != null) {
            return mapped;
        }
        log.warn("Could not map country '{}' to an ISO-2/3 code; sending raw value", trimmed);
        return trimmed;
    }

    private static Map<String, String> buildCountryNameMap() {
        Map<String, String> map = new HashMap<>();
        Locale ruLocale = Locale.forLanguageTag("ru");
        for (String iso : Locale.getISOCountries()) {
            Locale countryLocale = Locale.of("", iso);
            String ruName = countryLocale.getDisplayCountry(ruLocale);
            if (!ruName.isBlank()) {
                map.put(ruName.toLowerCase(Locale.ROOT), iso);
            }
            String enName = countryLocale.getDisplayCountry(Locale.ENGLISH);
            if (!enName.isBlank()) {
                map.put(enName.toLowerCase(Locale.ROOT), iso);
            }
        }
        // Common aliases in Russian and English
        map.put("россия", "RU");
        map.put("российская федерация", "RU");
        map.put("рф", "RU");
        map.put("russia", "RU");
        map.put("russian federation", "RU");
        map.put("беларусь", "BY");
        map.put("республика беларусь", "BY");
        map.put("белоруссия", "BY");
        map.put("рб", "BY");
        map.put("belarus", "BY");
        map.put("казахстан", "KZ");
        map.put("республика казахстан", "KZ");
        map.put("рк", "KZ");
        map.put("kazakhstan", "KZ");
        map.put("украина", "UA");
        map.put("ukraine", "UA");
        map.put("узбекистан", "UZ");
        map.put("uzbekistan", "UZ");
        map.put("сша", "US");
        map.put("соединенные штаты", "US");
        map.put("соединенные штаты америки", "US");
        map.put("usa", "US");
        map.put("united states", "US");
        map.put("великобритания", "GB");
        map.put("англия", "GB");
        map.put("uk", "GB");
        map.put("united kingdom", "GB");
        map.put("германия", "DE");
        map.put("germany", "DE");
        return Map.copyOf(map);
    }
}
