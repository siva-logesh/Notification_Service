package com.Projects.NotificationService.services;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.Projects.NotificationService.controllers.DTOs.ActiveUsersListResponse;
import com.Projects.NotificationService.controllers.DTOs.CreditBalanceResponse;
import com.Projects.NotificationService.controllers.DTOs.EmailHistoryResponse;
import com.Projects.NotificationService.controllers.DTOs.LedgerResponse;
import com.Projects.NotificationService.entites.CreditsLedger;
import com.Projects.NotificationService.entites.EmailNotification;
import com.Projects.NotificationService.entites.Users;
import com.Projects.NotificationService.exceptions.ResourceNotFoundException;
import com.Projects.NotificationService.repositories.CreditLedgerRepository;
import com.Projects.NotificationService.repositories.EmailNotificationRepository;
import com.Projects.NotificationService.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
//    private final APIKeyRepository apiKeyRepository;
    private final EmailNotificationRepository emailRepository;
    private final CreditLedgerRepository ledgerRepository;
    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;

//    public CreateApiKeyResponse createApiKey(Long userId, CreateAPIKeyRequest request) {
//
//        Users user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        String keyId = UUID.randomUUID().toString();
//        String rawSecret = UUID.randomUUID().toString();
//
//     
//        APIKey key = new APIKey();
//        key.setUser(user);
//        key.setKeyId(keyId);
//       key.setSecretHash(passwordEncoder.encode(rawSecret));
//        key.setNickName(request.getNickName());
//        key.setActive(true);
//
//        apiKeyRepository.save(key);
//
//        return new CreateApiKeyResponse(keyId, rawSecret);
//    }
//    
//
//    @Transactional(readOnly = true)
//    public Page<UserAPIKeyList> getApiKeys(
//    		Long userId,
//    		Pageable pageable) {
//
//    	return apiKeyRepository.findByUserUserId(userId, pageable)
//            .map(apiKey -> new UserAPIKeyList(
//                    apiKey.getId(),
//                    apiKey.getKeyId(),
//                    apiKey.getNickName(),
//                    apiKey.getStatus().name(),
//                    apiKey.isActive(),
//                    apiKey.getCreatedAt()
//            ));
//    }
  //@Transactional
  //public void toggleApiKey(
//          Long userId,
//          Long apiKeyId,
//          boolean active) {
  //
//      APIKey apiKey = apiKeyRepository
//              .findByIdAndUserUserId(apiKeyId, userId)
//              .orElseThrow(() -> new ResourceNotFoundException("API key not found"));
  //
//      apiKey.setActive(active);
  //
//      if (active) {
//          apiKey.setStatus(APIKey.Status.ACTIVE);
//      } else {
//          apiKey.setStatus(APIKey.Status.REVOKED);
//      }
  //}
    

@Transactional(readOnly = true)
public CreditBalanceResponse getCredits(Long userId) {

    Users user = userRepository.findById(userId)
            .orElseThrow(() ->
                    new ResourceNotFoundException("User not found"));

    return new CreditBalanceResponse(
            user.getCreditsBalance()
    );
}

@Transactional(readOnly = true)
public Page<EmailHistoryResponse> getEmails(
        Long userId,
        EmailNotification.EmailStatus status,
        LocalDateTime fromDate,
        LocalDateTime toDate,
        Pageable pageable) {

    return emailRepository.findWithFilters(
                    userId,
                    status,
                    fromDate,
                    toDate,
                    pageable)
            .map(email -> new EmailHistoryResponse(
                    email.getId(),
                    email.getRecipient(),
                    email.getSubject(),
                    email.getStatus().name(),
                    email.getRetryCount(),
                    email.getSentAt(),
                    email.getCreatedAt()
            ));
}

@Transactional(readOnly = true)
public Page<LedgerResponse> getLedger(
        Long userId,
        CreditsLedger.LedgerType type,
        LocalDateTime fromDate,
        LocalDateTime toDate,
        Pageable pageable) {

    return ledgerRepository.findWithFilters(
                    userId,
                    type,
                    fromDate,
                    toDate,
                    pageable)
            .map(entry -> new LedgerResponse(
                    entry.getId(),
                    entry.getType().name(),
                    entry.getAmount(),
                    entry.getReferenceType().name(),
                    entry.getReferenceId(),
                    entry.getDescription(),
                    entry.getCreatedAt()
            ));
}
public void deactivateUser(Long userId) {
    Users user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
    user.setIsActive(false);
}

public Page<ActiveUsersListResponse> getUsers(Pageable pageable) {
    return userRepository.findAll(pageable)
            .map(u -> new ActiveUsersListResponse(
                    u.getUserId(),
                    u.getUserEmail(),
                    u.getIsActive(),
                    u.getCreditsBalance()
            ));
}
@Transactional
public void addCredits(Long userId, Integer amount) {

    Users user = userRepository.findByIdForUpdate(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

    user.setCreditsBalance(user.getCreditsBalance() + amount);

    CreditsLedger ledger = new CreditsLedger();
    ledger.setUser(user);
    ledger.setType(CreditsLedger.LedgerType.CREDIT);
    ledger.setAmount(amount);
    ledger.setReferenceType(CreditsLedger.ReferenceType.MANUAL_ADJUSTMENT);
    ledger.setReferenceId(UUID.randomUUID().toString());
    ledger.setDescription("Admin added credits");

    ledgerRepository.save(ledger);
}

}
