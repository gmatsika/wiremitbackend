package com.gmatsika.forexservice.service.impl;

import com.gmatsika.forexservice.client.ForexApiClient;
import com.gmatsika.forexservice.enums.CurrencyPair;
import com.gmatsika.forexservice.model.ForexRate;
import com.gmatsika.forexservice.response.ApiResult;
import com.gmatsika.forexservice.service.RateAggregationService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateAggregationServiceImpl implements RateAggregationService {

    private final List<ForexApiClient> apiClients;

    @Value("${app.forex.markup:0.10}")
    private BigDecimal markup;

    @Value("${app.forex.min-sources:1}")
    private int minSources;

    @Override
    @CircuitBreaker(name = "forex-aggregation", fallbackMethod = "fallbackAggregateRates")
    @Retry(name = "forex-aggregation")
    public List<ForexRate> aggregateRatesForAllPairs() {
        try {
            var futures = Arrays.stream(CurrencyPair.values())
                    .map(pair -> CompletableFuture.supplyAsync(() -> aggregateRateForPair(pair)))
                    .toList();
            var rates = futures.stream()
                    .map(CompletableFuture::join)
                    .filter(rate -> rate != null)
                    .toList();
            return rates;
        } catch (Exception e) {
            throw new IllegalArgumentException("Error while aggregating rates", e);
        }

    }

    @Override
    @Cacheable(value = "forex-rates", key = "#currencyPair")
    public ForexRate aggregateRateForPair(CurrencyPair currencyPair) {
        try {
            log.debug("Aggregating rate for pair: {}", currencyPair);

            var futures = apiClients.stream()
                    .map(client -> CompletableFuture.supplyAsync(() ->
                            client.fetchRate(currencyPair.getBaseCurrency(), currencyPair.getTargetCurrency())))
                    .toList();

            var results = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();

            var successfulRates = results.stream()
                    .filter(result -> result instanceof ApiResult.Success)
                    .map(result -> (ApiResult.Success) result)
                    .map(success -> success.rates().get(currencyPair.getTargetCurrency()))
                    .filter(rate -> rate != null && rate.compareTo(BigDecimal.ZERO) > 0)
                    .toList();

            if (successfulRates.size() < minSources) {
                log.warn("Insufficient sources for {}: {} (minimum: {})",
                        currencyPair, successfulRates.size(), minSources);
                return null;
            }

            var averageRate = calculateAverage(successfulRates);
            var customerRate = averageRate.add(markup);

            var rate = ForexRate.builder()
                    .currencyPair(currencyPair)
                    .averageRate(averageRate)
                    .customerRate(customerRate)
                    .sourcesCount(successfulRates.size())
                    .build();

            log.debug("Aggregated rate for {}: avg={}, customer={}, sources={}",
                    currencyPair, averageRate, customerRate, successfulRates.size());

            return rate;
        } catch (Exception e) {
            throw new IllegalArgumentException("Error while aggregating rates", e);
        }
    }

    private BigDecimal calculateAverage(List<BigDecimal> rates) {
        try {
            var sum = rates.stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            return sum.divide(new BigDecimal(rates.size()), 6, RoundingMode.HALF_UP);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error while calculating average", e);
        }
    }

    @Override
    public List<ForexRate> fallbackAggregateRates(Exception ex) {
        log.error("Circuit breaker activated for forex aggregation", ex);
        return List.of();
    }
}
