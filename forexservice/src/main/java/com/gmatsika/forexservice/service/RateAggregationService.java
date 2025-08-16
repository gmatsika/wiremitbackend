package com.gmatsika.forexservice.service;

import com.gmatsika.forexservice.enums.CurrencyPair;
import com.gmatsika.forexservice.model.ForexRate;

import java.util.List;

public interface RateAggregationService {
    List<ForexRate> aggregateRatesForAllPairs();

    ForexRate aggregateRateForPair(CurrencyPair currencyPair);

    List<ForexRate> fallbackAggregateRates(Exception ex);
}
