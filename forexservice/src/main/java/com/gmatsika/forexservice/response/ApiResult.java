package com.gmatsika.forexservice.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.Map;

public sealed interface ApiResult permits ApiResult.Success, ApiResult.Failure {

    @Builder
    record Success(
            String source,
            Map<String, BigDecimal> rates,
            long responseTimeMs
    ) implements ApiResult {}

    @Builder
    record Failure(
            String source,
            String errorMessage,
            Exception exception
    ) implements ApiResult {}
}
