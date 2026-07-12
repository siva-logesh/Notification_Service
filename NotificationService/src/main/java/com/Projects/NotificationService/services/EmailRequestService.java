package com.Projects.NotificationService.services;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.Projects.NotificationService.controllers.DTOs.SendEmailRequest;
import com.Projects.NotificationService.entites.CreditsLedger;
import com.Projects.NotificationService.entites.EmailNotification;
import com.Projects.NotificationService.entites.EmailNotification.EmailStatus;
import com.Projects.NotificationService.entites.Users;
import com.Projects.NotificationService.events.EmailProcessorEvent;
import com.Projects.NotificationService.repositories.CreditLedgerRepository;
import com.Projects.NotificationService.repositories.EmailNotificationRepository;
import com.Projects.NotificationService.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailRequestService {

    private final UserRepository userRepository;

    private final CreditService creditService;

    private final CreditLedgerRepository ledgerRepository;

    private final EmailNotificationRepository emailRepository;

    private final ApplicationEventPublisher publisher;

    @Transactional
    public Long createEmailRequest(
            Long userId,
            SendEmailRequest request
    ) {

        Users user =
                creditService
                        .lockAndValidateUser(userId);

        creditService.deductCredit(user);

        EmailNotification email =
                new EmailNotification();

        email.setUser(user);
        email.setRecipient(request.getRecipient());
        email.setSubject(request.getSubject());
        email.setBody(request.getBody());
        email.setStatus(EmailStatus.PENDING);

        emailRepository.save(email);

        CreditsLedger ledger =
                new CreditsLedger();

        ledger.setUser(user);

        ledger.setType(
                CreditsLedger.LedgerType.DEBIT
        );

        ledger.setAmount(1);

        ledger.setReferenceId(
                "EMAIL:" + email.getId()
        );

        ledgerRepository.save(ledger);

        publisher.publishEvent(
                new EmailProcessorEvent(
                        email.getId()
                )
        );

        return email.getId();
    }
}

