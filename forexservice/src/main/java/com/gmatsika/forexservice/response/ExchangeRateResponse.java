package com.gmatsika.forexservice.response;

import java.util.Map;

public record ExchangeRateResponse(
            String base,
            String date,
            Map<String, Double> rates
    ) {
    }