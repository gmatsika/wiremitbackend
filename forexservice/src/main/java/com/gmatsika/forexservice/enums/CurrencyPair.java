package com.gmatsika.forexservice.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum CurrencyPair {
    USD_GBP("USD", "GBP", "US Dollar to British Pound"),
    USD_ZAR("USD", "ZAR", "US Dollar to South African Rand"),
    ZAR_GBP("ZAR", "GBP", "South African Rand to British Pound");

    private final String baseCurrency;
    private final String targetCurrency;
    private final String description;

    public static CurrencyPair fromString(String pairString) {
        return switch (pairString.toUpperCase().replace("-", "_")) {
            case "USD_GBP" -> USD_GBP;
            case "USD_ZAR" -> USD_ZAR;
            case "ZAR_GBP" -> ZAR_GBP;
            default -> throw new IllegalArgumentException("Unsupported currency pair: " + pairString);
        };
    }

    @Override
    public String toString() {
        return baseCurrency + "-" + targetCurrency;
    }
}
