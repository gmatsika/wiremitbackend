package com.gmatsika.forexservice.service;

import com.gmatsika.forexservice.enums.CurrencyPair;
import com.gmatsika.forexservice.model.ForexRate;
import com.gmatsika.forexservice.response.ForexRateResponse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ForexRateService {
    List<ForexRateResponse> getCurrentRates();

    ForexRateResponse getCurrentRateForPair(CurrencyPair currencyPair);

    List<ForexRateResponse> getHistoricalRates(CurrencyPair currencyPair, LocalDateTime from, LocalDateTime to, int limit);

    List<ForexRateResponse> getAllHistoricalRates(LocalDateTime from, LocalDateTime to, int limit);

    int refreshAllRates();

    long getTotalRatesCount();

    LocalDateTime getLastRefreshTime();

    List<ForexRate> getRecentRates(int hours);

    List<Map<String, String>> getSupportedPairs();
}
