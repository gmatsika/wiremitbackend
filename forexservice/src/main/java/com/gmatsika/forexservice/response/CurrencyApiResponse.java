package com.gmatsika.forexservice.response;

import java.util.Map;

public record CurrencyApiResponse(
        Map<String, CurrencyData> data
) {
}
