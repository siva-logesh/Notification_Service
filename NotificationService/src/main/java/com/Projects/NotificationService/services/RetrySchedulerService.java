package com.Projects.NotificationService.services;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RetrySchedulerService {
    private final RetryService retryService;

    @Scheduled(fixedDelayString = "${email.retry.scheduler.fixed-delay-ms}")
    public void runRetryJob() {
        retryService.processRetries();
    }

}
