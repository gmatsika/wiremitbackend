package com.gmatsika.forexservice.response;

import com.gmatsika.forexservice.model.ForexRate;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record ForexRateResponse(
        String id,
        String currencyPair,
        BigDecimal averageRate,
        BigDecimal customerRate,
        Integer sourcesCount,
        LocalDateTime timestamp
) {
    public static ForexRateResponse from(ForexRate rate) {
        return ForexRateResponse.builder()
                .id(rate.getId())
                .currencyPair(rate.getCurrencyPair().toString())
                .averageRate(rate.getAverageRate())
                .customerRate(rate.getCustomerRate())
                .sourcesCount(rate.getSourcesCount())
                .timestamp(rate.getCreatedAt())
                .build();
    }
}
