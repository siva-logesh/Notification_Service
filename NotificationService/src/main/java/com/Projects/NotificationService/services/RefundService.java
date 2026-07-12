package com.Projects.NotificationService.services;

import org.springframework.stereotype.Service;

import com.Projects.NotificationService.entites.EmailNotification;
import com.Projects.NotificationService.entites.Users;
import com.Projects.NotificationService.repositories.CreditLedgerRepository;
import com.Projects.NotificationService.repositories.EmailNotificationRepository;
import com.Projects.NotificationService.repositories.UserRepository;
import com.Projects.NotificationService.entites.CreditsLedger;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefundService {



	    private final EmailNotificationRepository emailRepository;
	    private final CreditLedgerRepository ledgerRepository;
	    private final UserRepository userRepository;

	    @Transactional
	    public void processRefund(Long emailId) {

	        EmailNotification email = emailRepository.findById(emailId)
	                .orElseThrow(() -> new RuntimeException("Email not found"));

	        Long userId = email.getUser().getUserId();

	        // ✅ 1. IDEMPOTENCY CHECK (CRITICAL)
	        boolean alreadyRefunded = ledgerRepository.existsByReferenceTypeAndReferenceId(
	                CreditsLedger.ReferenceType.REFUND,
	                emailId.toString()
	        );

	        if (alreadyRefunded) {
	            //log.info("Refund already processed for emailId={}", emailId);
	            return;
	        }

	        // ✅ 2. LOCK USER
	        Users user = userRepository.findByIdForUpdate(userId)
	                .orElseThrow(() -> new RuntimeException("User not found"));

	        // ✅ 3. ADD CREDIT BACK
	        user.setCreditsBalance(user.getCreditsBalance() + 1);

	        // ✅ 4. CREATE LEDGER ENTRY (IMMUTABLE)
	        CreditsLedger ledger = new CreditsLedger();
	        ledger.setUser(user);
	        ledger.setType(CreditsLedger.LedgerType.CREDIT);
	        ledger.setAmount(1);
	        ledger.setReferenceType(CreditsLedger.ReferenceType.REFUND);
	        ledger.setReferenceId(emailId.toString());
	        ledger.setDescription("Refund for failed email");

	        ledgerRepository.save(ledger);

	        //log.info("Refund successful for emailId={} userId={}", emailId, userId);
	    }
	    public boolean isRefunded(Long emailId) {
	        return ledgerRepository.existsByReferenceTypeAndReferenceId(
	            CreditsLedger.ReferenceType.REFUND,
	            emailId.toString()
	        );
	    }
	}
