package com.gmatsika.forexservice.controller;

import com.gmatsika.forexservice.enums.CurrencyPair;
import com.gmatsika.forexservice.response.ForexRateResponse;
import com.gmatsika.forexservice.service.ForexRateService;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/forex")
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
@Slf4j
@Validated
public class ForexController {

    private final ForexRateService forexRateService;

    @GetMapping("/rates")
    public ResponseEntity<List<ForexRateResponse>> getCurrentRates() {
        return ResponseEntity.ok(forexRateService.getCurrentRates());
    }

    @GetMapping("/rates/{currency}")
    public ResponseEntity<ForexRateResponse> getRateForCurrency(@PathVariable
                                                                @Pattern(regexp = "^[A-Z]{3}-[A-Z]{3}$",
                                                                        message = "Currency pair must be in format XXX-YYY")
                                                                String currency) {
        return ResponseEntity.ok(forexRateService.getCurrentRateForPair(CurrencyPair.fromString(currency)));
    }

    @GetMapping("/historical/rates")
    public ResponseEntity<List<ForexRateResponse>> getHistoricalRates(
            @RequestParam(required = false)
            @Pattern(regexp = "^[A-Z]{3}-[A-Z]{3}$")
            String currencyPair,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,
            @RequestParam(defaultValue = "100")
            int limit) {
        if (currencyPair != null) {
            var pair = CurrencyPair.fromString(currencyPair);
            return ResponseEntity.ok(forexRateService.getHistoricalRates(pair, from, to, limit));
        } else {
            return ResponseEntity.ok(forexRateService.getAllHistoricalRates(from, to, limit));
        }
    }

    @PostMapping("/rates/refresh")
    public ResponseEntity<Map<String, Object>> refreshRates() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Rates refreshed successfully");
        response.put("refreshedPairs", forexRateService.refreshAllRates());
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/supported-pairs")
    public ResponseEntity<List<Map<String, String>>> getSupportedPairs() {
        return ResponseEntity.ok(forexRateService.getSupportedPairs());
    }
}
