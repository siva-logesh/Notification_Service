package com.Projects.NotificationService.services;

import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Projects.NotificationService.controllers.DTOs.EmailStatusResponse;
import com.Projects.NotificationService.controllers.DTOs.SendEmailRequest;
import com.Projects.NotificationService.entites.CreditsLedger;
import com.Projects.NotificationService.entites.EmailNotification;
import com.Projects.NotificationService.entites.Users;
import com.Projects.NotificationService.events.EmailProcessorEvent;
import com.Projects.NotificationService.exceptions.InsufficientCreditsException;
import com.Projects.NotificationService.repositories.CreditLedgerRepository;
import com.Projects.NotificationService.repositories.EmailNotificationRepository;
import com.Projects.NotificationService.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailApplicationService {
	private final UserRepository userRepository;
    private final EmailNotificationRepository emailRepository;
    private final CreditLedgerRepository ledgerRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Long sendEmail(Users user, SendEmailRequest request, String idempotencyKey) {

        Long userId = user.getUserId();

        // ✅ 1. IDEMPOTENCY CHECK
        Optional<EmailNotification> existing =
                emailRepository.findByUserUserIdAndIdempotencyKey(userId, idempotencyKey);

        if (existing.isPresent()) {
            return existing.get().getId();
        }

        // ✅ 2. LOCK USER (PESSIMISTIC)
        Users lockedUser = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ 3. VALIDATE CREDITS
        if (lockedUser.getCreditsBalance() <= 0) {
            throw new InsufficientCreditsException();
        }

        // ✅ 4. DEDUCT CREDIT
        lockedUser.setCreditsBalance(lockedUser.getCreditsBalance() - 1);

        // ✅ 5. CREATE EMAIL ENTITY
        EmailNotification email = new EmailNotification();
        email.setUser(lockedUser);
        email.setRecipient(request.getRecipient());
        email.setSubject(request.getSubject());
        email.setBody(request.getBody());
        email.setStatus(EmailNotification.EmailStatus.PROCESSING);
        email.setRetryCount(0);
        email.setMaxRetryCount(3); // will externalize later
        email.setIdempotencyKey(idempotencyKey);
        try {
            emailRepository.save(email);
        } catch (DataIntegrityViolationException ex) {
            return emailRepository
                .findByUserUserIdAndIdempotencyKey(userId, idempotencyKey)
                .map(EmailNotification::getId)
                .orElseThrow(() -> ex);
        }

        // ✅ 6. CREATE LEDGER ENTRY
        CreditsLedger ledger = new CreditsLedger();
        ledger.setUser(lockedUser);
        ledger.setType(CreditsLedger.LedgerType.DEBIT);
        ledger.setAmount(1);
        ledger.setReferenceType(CreditsLedger.ReferenceType.EMAIL);
        ledger.setReferenceId(email.getId().toString());
        ledger.setDescription("Email send debit");

        ledgerRepository.save(ledger);

        // ✅ 7. PUBLISH EVENT (AFTER COMMIT SAFE)
        eventPublisher.publishEvent(new EmailProcessorEvent(email.getId()));

        return email.getId();
    }
    public EmailStatusResponse getStatus(Long id, Long userId) {

        EmailNotification email = emailRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Email not found"));

        if (!(email.getUser().getUserId()==userId)) {
            throw new AccessDeniedException("Unauthorized");
        }

        return new EmailStatusResponse(
                id,
                email.getStatus().name(),
                email.getRetryCount(),
                email.getFailureReason(),
                email.getProviderResponse(),
                email.getSentAt()
        );
    }

}
