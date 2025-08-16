package com.gmatsika.forexservice.service.impl;

import com.gmatsika.forexservice.enums.CurrencyPair;
import com.gmatsika.forexservice.model.ForexRate;
import com.gmatsika.forexservice.repository.ForexRateRepository;
import com.gmatsika.forexservice.response.ForexRateResponse;
import com.gmatsika.forexservice.service.ForexRateService;
import com.gmatsika.forexservice.service.RateAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ForexRateServiceImpl implements ForexRateService {
    private final ForexRateRepository forexRateRepository;
    private final RateAggregationService rateAggregationService;

    @Cacheable(value = "current-rates")
    @Transactional(readOnly = true)
    @Override
    public List<ForexRateResponse> getCurrentRates() {
        try {
            return forexRateRepository.findLatestRatesForAllPairs().stream().map(ForexRateResponse::from).toList();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Cacheable(value = "current-rate", key = "#currencyPair")
    @Transactional(readOnly = true)
    @Override
    public ForexRateResponse getCurrentRateForPair(CurrencyPair currencyPair) {
        try {
            var rate = forexRateRepository.findLatestRateForPair(currencyPair);
            if (rate == null) {
                throw new NullPointerException("Forex rate not found");
            }
            return ForexRateResponse.from(rate);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<ForexRateResponse> getHistoricalRates(CurrencyPair currencyPair, LocalDateTime from, LocalDateTime to, int limit) {
        try {
            var pageable = PageRequest.of(0, limit, Sort.by("createdAt").descending());

            if (from != null && to != null) {
                return forexRateRepository.findByCurrencyPairAndCreatedAtBetween(currencyPair, from, to, pageable).stream()
                        .map(ForexRateResponse::from)
                        .toList();
            } else if (from != null) {
                return forexRateRepository.findByCurrencyPairAndCreatedAtAfter(currencyPair, from, pageable).stream()
                        .map(ForexRateResponse::from)
                        .toList();
            } else if (to != null) {
                return forexRateRepository.findByCurrencyPairAndCreatedAtBefore(currencyPair, to, pageable).stream()
                        .map(ForexRateResponse::from)
                        .toList();
            } else {
                return forexRateRepository.findByCurrencyPair(currencyPair, pageable).stream()
                        .map(ForexRateResponse::from)
                        .toList();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<ForexRateResponse> getAllHistoricalRates(LocalDateTime from, LocalDateTime to, int limit) {
        try {
            var pageable = PageRequest.of(0, limit, Sort.by("createdAt").descending());

            if (from != null && to != null) {
                return forexRateRepository.findByCreatedAtBetween(from, to, pageable).stream().map(ForexRateResponse::from)
                        .toList();
            } else if (from != null) {
                return forexRateRepository.findByCreatedAtAfter(from, pageable).stream().map(ForexRateResponse::from)
                        .toList();
            } else if (to != null) {
                return forexRateRepository.findByCreatedAtBefore(to, pageable).stream().map(ForexRateResponse::from)
                        .toList();
            } else {
                return forexRateRepository.findAll(pageable).getContent().stream().map(ForexRateResponse::from)
                        .toList();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @CacheEvict(value = {"current-rates", "current-rate"}, allEntries = true)
    @Override
    public int refreshAllRates() {
        try {
            var newRates = rateAggregationService.aggregateRatesForAllPairs();
            var savedRates = newRates.stream().map(forexRateRepository::save).toList();
            return savedRates.size();
        } catch (Exception e) {
            log.error("Failed to refresh forex rates", e);
            return 0;
        }
    }

    @Transactional(readOnly = true)
    @Override
    public long getTotalRatesCount() {
        try {
            return forexRateRepository.count();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public LocalDateTime getLastRefreshTime() {
        try {
            return forexRateRepository.findLatestTimestamp().orElse(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<ForexRate> getRecentRates(int hours) {
        try {
            var since = LocalDateTime.now().minusHours(hours);
            return forexRateRepository.findByCreatedAtAfterOrderByCreatedAtDesc(since);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Map<String, String>> getSupportedPairs() {
        var pairs = Arrays.stream(CurrencyPair.values())
                .map(pair -> Map.of(
                        "pair", pair.toString(),
                        "baseCurrency", pair.getBaseCurrency(),
                        "targetCurrency", pair.getTargetCurrency(),
                        "description", pair.getDescription()
                ))
                .toList();
        return pairs;
    }
}
