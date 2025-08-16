package com.gmatsika.forexservice.client;

import com.gmatsika.forexservice.response.ApiResult;
import com.gmatsika.forexservice.response.FreeCurrencyResponse;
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
public class FreeCurrencyApiClient implements ForexApiClient {

    private final RestTemplate restTemplate;

    @Value("${app.forex.api.freecurrency.url:https://api.freecurrencyapi.com/v1/latest}")
    private String baseUrl;

    @Value("${app.forex.api.freecurrency.key:}")
    private String apiKey;

    @Override
    public ApiResult fetchRate(String baseCurrency, String targetCurrency) {
        var startTime = System.currentTimeMillis();

        try {
            if (apiKey == null || apiKey.trim().isEmpty()) {
                log.debug("Free Currency API key not provided, skipping FreeCurrencyApi");
                return ApiResult.Failure.builder()
                        .source(getSourceName())
                        .errorMessage("API key not configured")
                        .build();
            }

            var url = String.format("%s?apikey=%s&base_currency=%s&currencies=%s",
                    baseUrl, apiKey, baseCurrency, targetCurrency);

            log.debug("Fetching rate from Free Currency API: {}", url.replaceAll("apikey=[^&]*", "apikey=***"));

            var response = restTemplate.getForObject(url, FreeCurrencyResponse.class);

            if (response != null && response.data() != null) {
                var rateValue = response.data().get(targetCurrency);
                if (rateValue != null) {
                    var rates = Map.of(targetCurrency, BigDecimal.valueOf(rateValue));
                    var responseTime = System.currentTimeMillis() - startTime;

                    log.debug("Successfully fetched {}/{} from Free Currency API: {}",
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
            log.error("Error fetching from Free Currency API: {}", e.getMessage());
            return ApiResult.Failure.builder()
                    .source(getSourceName())
                    .errorMessage(e.getMessage())
                    .exception(e)
                    .build();
        }
    }

    @Override
    public String getSourceName() {
        return "FreeCurrency-API";
    }
}
