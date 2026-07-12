package com.Projects.NotificationService.services;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import com.Projects.NotificationService.config.RetrySchedulerProperties;
import com.Projects.NotificationService.entites.EmailNotification;
import com.Projects.NotificationService.events.EmailProcessorEvent;
import com.Projects.NotificationService.repositories.EmailNotificationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class RetryService {

    private final EmailNotificationRepository emailRepository;
    private final EmailProcessorService emailProcessorService;
    private final RetrySchedulerProperties schedulerProperties;
    private ApplicationEventPublisher eventPublisher;

    @Transactional
    public void processRetries() {

        List<EmailNotification> emails =
                emailRepository.findEligibleForRetryWithLock(schedulerProperties.getBatchSize());

        if (emails.isEmpty()) {
            return;
        }

        //log.info("Retry batch picked size={}", emails.size());

        for (EmailNotification email : emails) {
            try {
                // ✅ Mark as PROCESSING before async
                email.setStatus(EmailNotification.EmailStatus.PROCESSING);
                email.setLastAttemptAt(LocalDateTime.now());
                //triggerAsyncAfterCommit(email.getId());
                eventPublisher.publishEvent(new EmailProcessorEvent(email.getId()));

            } catch (Exception ex) {
                //log.error("Error marking retry email id={} ", email.getId(), ex);
            }
        }
        
    }


}

