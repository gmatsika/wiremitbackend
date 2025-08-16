package com.gmatsika.forexservice.client;

import com.gmatsika.forexservice.response.ApiResult;
import com.gmatsika.forexservice.response.CurrencyApiResponse;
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
public class CurrencyApiClient implements ForexApiClient {

    private final RestTemplate restTemplate;

    @Value("${app.forex.api.currencyapi.url:https://api.currencyapi.com/v3/latest}")
    private String baseUrl;

    @Value("${app.forex.api.currencyapi.key:}")
    private String apiKey;

    @Override
    public ApiResult fetchRate(String baseCurrency, String targetCurrency) {
        var startTime = System.currentTimeMillis();

        try {
            if (apiKey == null || apiKey.trim().isEmpty()) {
                log.debug("Currency API key not provided, skipping CurrencyApi");
                return ApiResult.Failure.builder()
                        .source(getSourceName())
                        .errorMessage("API key not configured")
                        .build();
            }

            var url = String.format("%s?apikey=%s&base_currency=%s&currencies=%s",
                    baseUrl, apiKey, baseCurrency, targetCurrency);

            log.debug("Fetching rate from Currency API: {}", url.replaceAll("apikey=[^&]*", "apikey=***"));

            var response = restTemplate.getForObject(url, CurrencyApiResponse.class);

            if (response != null && response.data() != null) {
                var currencyData = response.data().get(targetCurrency);
                if (currencyData != null && currencyData.value() != null) {
                    var rates = Map.of(targetCurrency, BigDecimal.valueOf(currencyData.value()));
                    var responseTime = System.currentTimeMillis() - startTime;

                    log.debug("Successfully fetched {}/{} from Currency API: {}",
                            baseCurrency, targetCurrency, currencyData.value());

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
            log.error("Error fetching from Currency API: {}", e.getMessage());
            return ApiResult.Failure.builder()
                    .source(getSourceName())
                    .errorMessage(e.getMessage())
                    .exception(e)
                    .build();
        }
    }

    @Override
    public String getSourceName() {
        return "Currency-API";
    }
}
