package com.Projects.NotificationService.services;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Projects.NotificationService.controllers.DTOs.ActiveUsersListResponse;
import com.Projects.NotificationService.controllers.DTOs.UserAPIKeyList;
import com.Projects.NotificationService.entites.APIKey;
import com.Projects.NotificationService.entites.CreditsLedger;
import com.Projects.NotificationService.entites.Users;
import com.Projects.NotificationService.repositories.APIKeyRepository;
import com.Projects.NotificationService.repositories.CreditLedgerRepository;
import com.Projects.NotificationService.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

	private final UserRepository userRepository;
    private final APIKeyRepository apiKeyRepository;
    private final CreditLedgerRepository ledgerRepository;

    public Page<ActiveUsersListResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(u -> new ActiveUsersListResponse(
                        u.getUserId(),
                        u.getUserEmail(),
                        u.getIsActive(),
                        u.getCreditsBalance()
                ));
    }

    public List<UserAPIKeyList> getUserApiKeys(Long userId) {
        return apiKeyRepository.findByUser_UserId(userId)
        		.stream()
                .map(k -> new UserAPIKeyList(
                        k.getId(),
                        k.getKeyId(),
                        k.getNickName(),
                        k.getStatus().name(),
                        k.isActive(),
                        k.getCreatedAt()
                )).toList();
    }

    // ✅ CRITICAL TRANSACTION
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

    public void deactivateUser(Long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsActive(false);
    }

    public void deactivateApiKey(Long id) {
        APIKey key = apiKeyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("API key not found"));

        key.setActive(false);
        key.setStatus(APIKey.Status.REVOKED);
    }

}
