package com.Projects.NotificationService.services;

import java.time.LocalDateTime;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.Projects.NotificationService.EmailProvider.GmailEmailProvider;
import com.Projects.NotificationService.Utilities.JsonUtil;
import com.Projects.NotificationService.config.RetryConfig;
import com.Projects.NotificationService.entites.EmailNotification;
import com.Projects.NotificationService.entites.EmailSendResult;
import com.Projects.NotificationService.repositories.EmailNotificationRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailProcessorService {
	private final EmailNotificationRepository emailRepository;
//    private final EmailProviderFactory providerFactory;
    private final GmailEmailProvider provider;
    private final EmailStatusUpdateService emailstatusupdate;

    private final JsonUtil jsonUtil;

    @Async("emailExecutor")
    public void process(Long emailId) {

        EmailNotification email = emailRepository.findById(emailId)
                .orElseThrow(() -> new RuntimeException("Email not found"));

        // ✅ Safety check
        if (email.getStatus() != EmailNotification.EmailStatus.PROCESSING) {
            return;
        }

        try {
            GmailEmailProvider provider = this.provider;

            EmailSendResult result = provider.send(
                    email.getRecipient(),
                    email.getSubject(),
                    email.getBody()
            );

            // ✅ persist provider response + last attempt
            email.setProviderResponse(serialize(result));
            email.setLastAttemptAt(LocalDateTime.now());

            if (result.isSuccess()) {
            	emailstatusupdate.markAsSent(email);
            } else {
                // wrap provider failure as exception-like input
            	emailstatusupdate.handleFailure(email, new RuntimeException(result.getProviderMessage()));
            }

        } catch (Exception ex) {

            // ✅ persist failure response
            EmailSendResult result = EmailSendResult.builder()
                    .success(false)
                    .providerMessage(ex.getMessage())
                    .errorCode("PROCESSOR_EXCEPTION")
                    .build();

            email.setProviderResponse(serialize(result));
            email.setLastAttemptAt(LocalDateTime.now());

            emailstatusupdate.handleFailure(email, ex);
        }
    }
    private String serialize(EmailSendResult result) {
        return jsonUtil.toJson(result);
    }
       



}
