package com.gmatsika.forexservice.client;

import com.gmatsika.forexservice.response.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Random;

@Component
@ConditionalOnProperty(name = "app.forex.mock-client.enabled", havingValue = "true")
@Slf4j
public class MockApiClient implements ForexApiClient {

    private final Random random = new Random();

    @Override
    public ApiResult fetchRate(String baseCurrency, String targetCurrency) {
        try {
            Thread.sleep(100 + random.nextInt(200));

            var mockRate = switch (baseCurrency + "-" + targetCurrency) {
                case "USD-GBP" -> 0.80 + (random.nextDouble() * 0.05);
                case "USD-ZAR" -> 18.0 + (random.nextDouble() * 2.0);
                case "ZAR-GBP" -> 0.045 + (random.nextDouble() * 0.005);
                default -> 1.0 + (random.nextDouble() * 0.1);
            };

            var rates = Map.of(targetCurrency, BigDecimal.valueOf(mockRate));

            log.debug("Mock API returned {}/{}: {}", baseCurrency, targetCurrency, mockRate);

            return ApiResult.Success.builder()
                    .source(getSourceName())
                    .rates(rates)
                    .responseTimeMs(100L + random.nextInt(200))
                    .build();

        } catch (Exception e) {
            return ApiResult.Failure.builder()
                    .source(getSourceName())
                    .errorMessage("Mock API error")
                    .exception(e)
                    .build();
        }
    }

    @Override
    public String getSourceName() {
        return "Mock-API";
    }
}
