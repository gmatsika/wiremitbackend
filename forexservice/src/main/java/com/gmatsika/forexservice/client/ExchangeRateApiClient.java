package com.gmatsika.forexservice.client;

import com.gmatsika.forexservice.response.ApiResult;
import com.gmatsika.forexservice.response.ExchangeRateResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateApiClient implements ForexApiClient {

    private final RestTemplate restTemplate;

    @Value("${app.forex.api.exchangerate.url:https://api.exchangerate-api.com/v4/latest}")
    private String baseUrl;


    @Override
    public ApiResult fetchRate(String baseCurrency, String targetCurrency) {
        var startTime = System.currentTimeMillis();

        try {
            var url =String.format("%s/%s", baseUrl, baseCurrency);
            log.debug("Fetching rate from ExchangeRate API: {}", url);

            var response = restTemplate.getForObject(url, ExchangeRateResponse.class);

            if (response != null && response.rates() != null) {
                var rateValue = response.rates().get(targetCurrency);
                if (rateValue != null) {
                    var rates = Map.of(targetCurrency, BigDecimal.valueOf(rateValue));
                    var responseTime = System.currentTimeMillis() - startTime;

                    log.debug("Successfully fetched {}/{} from ExchangeRate API: {}",
                            baseCurrency, targetCurrency, rateValue);

                    return ApiResult.Success.builder()
                            .source(getSourceName())
                            .rates(rates)
                            .responseTimeMs(responseTime)
                            .build();
                }
            }

            return ApiResult.Failure.builder()
                    .source(getSourceName())
                    .errorMessage("No rate found for " + baseCurrency + "/" + targetCurrency)
                    .build();

        } catch (Exception e) {
            log.error("Error fetching from ExchangeRate API: {}", e.getMessage());
            return ApiResult.Failure.builder()
                    .source(getSourceName())
                    .errorMessage(e.getMessage())
                    .exception(e)
                    .build();
        }
    }

    @Override
    public String getSourceName() {
        return "ExchangeRate-API";
    }
}
