package com.Projects.NotificationService.services;

import java.time.LocalDateTime;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.Projects.NotificationService.EmailProvider.GmailEmailProvider;
import com.Projects.NotificationService.Utilities.JsonUtil;
import com.Projects.NotificationService.config.RetryConfig;
import com.Projects.NotificationService.entites.EmailNotification;
import com.Projects.NotificationService.events.RefundTriggeredEvent;
import com.Projects.NotificationService.repositories.EmailNotificationRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailStatusUpdateService {
    private final RetryConfig config;
    private ApplicationEventPublisher applicationEventPublisher;
    @Transactional
    public void markAsSent(EmailNotification email) {
        email.setStatus(EmailNotification.EmailStatus.SENT);
        email.setSentAt(LocalDateTime.now());
        email.setLastAttemptAt(LocalDateTime.now());
    }
    @Transactional
    public void handleFailure(EmailNotification email, Exception ex) {

        email.setLastAttemptAt(LocalDateTime.now());
        email.setFailureReason(ex.getMessage());

        int nextRetry = email.getRetryCount() + 1;

        if (nextRetry >= email.getMaxRetryCount()) {
            email.setStatus(EmailNotification.EmailStatus.FAILED);
            email.setRetryCount(nextRetry);
            applicationEventPublisher.publishEvent(new RefundTriggeredEvent(email.getId()));
            return;
        }

        email.setRetryCount(nextRetry);
        email.setStatus(EmailNotification.EmailStatus.PENDING_RETRY);
        email.setNextRetryAt(calculateNextRetryTime(nextRetry));
    }
    public LocalDateTime calculateNextRetryTime(int retryCount) {
        if (retryCount <= config.getMaxAttempts()) {
            int delaySeconds = config.getDelays().get(retryCount - 1);
            return LocalDateTime.now().plusSeconds(delaySeconds);
        }
        return LocalDateTime.now().plusSeconds(1000);
    }

}
