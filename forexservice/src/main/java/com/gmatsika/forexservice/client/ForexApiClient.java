package com.gmatsika.forexservice.client;


import com.gmatsika.forexservice.response.ApiResult;

public interface ForexApiClient {
    ApiResult fetchRate(String baseCurrency, String targetCurrency);
    String getSourceName();
}
