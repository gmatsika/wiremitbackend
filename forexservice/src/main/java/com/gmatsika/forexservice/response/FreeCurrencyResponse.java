package com.gmatsika.forexservice.response;

import java.util.Map;

public record FreeCurrencyResponse(
        Map<String, Double> data
) {}
