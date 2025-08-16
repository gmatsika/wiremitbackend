package com.gmatsika.forexservice.schedule;

import com.gmatsika.forexservice.service.ForexRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ForexRateSchedule {
    private final ForexRateService forexRateService;

    @Scheduled(fixedRate = 3600000) // Every hour
    @CacheEvict(value = {"current-rates", "current-rate"}, allEntries = true)
    public void scheduledRateRefresh() {
        log.info("Starting scheduled forex rate refresh");
        var refreshedCount = forexRateService.refreshAllRates();
        log.info("Scheduled refresh completed. Refreshed {} rates", refreshedCount);
    }
}
