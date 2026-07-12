package com.Projects.NotificationService.services;

import com.Projects.NotificationService.controllers.DTOs.*;
import com.Projects.NotificationService.entites.*;
import com.Projects.NotificationService.exceptions.ResourceNotFoundException;
import com.Projects.NotificationService.repositories.*;
import com.Projects.NotificationService.Utilities.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class ApiKeyService {

    private static final int MAX_KEYS_PER_USER = 10;

    private final APIKeyRepository apiKeyRepository;
    private final UserAuthRepository userAuthRepository;

//    public ApiKeyService(APIKeyRepository apiKeyRepository) {
//        this.apiKeyRepository = apiKeyRepository;
//    }

    @Transactional
    public ApiKeyResponseDTO createApiKey(Long userId, ApiKeyRequestDTO request) {

        // 1. Enforce max keys per user
        List<APIKey> existingKeys = apiKeyRepository.findByUser_UserId(userId);
        if (existingKeys.size() >= MAX_KEYS_PER_USER) {
            throw new IllegalStateException("Maximum number of API keys reached for this user");
        }

        // 2. Generate keyId and secret
        String keyId = ApiKeyGenerator.generateKeyId(8);
        String secret = ApiKeyGenerator.generateSecret(32);

        // 3. Hash secret
        String secretHash = ApiKeyGenerator.hashSecret(secret);

        // 4. Save entity
//        Optional<Users> user1=userAuthRepository.findByUserid(userId);
//        if(user1!=null)
//        {
//        	Users user=(Users)user1;
//        }

Users user = userAuthRepository.findByUserId(userId)
        .orElseThrow(() -> new RuntimeException("User not found"));

        APIKey apiKey = new APIKey();
        apiKey.setUser(user);
        apiKey.setKeyId(keyId);
        apiKey.setSecretHash(secretHash);
        apiKey.setNickName(request.name());
        apiKey.setScopes(" ");//(String.join(",", request.scopes()));
        apiKey.setExpiresAt(request.expiresAt());

        apiKeyRepository.save(apiKey);

        // 5. Return full key once
        return new ApiKeyResponseDTO(
                String.format("%s.%s", keyId, secret),
                keyId,
                request.name()
        );
    }

    // Optional: list keys for user (mask secret)
    @Transactional(readOnly = true)
    public List<ApiKeyResponseDTO> listApiKeys(Long userId) {
        return apiKeyRepository.findByUser_UserId(userId).stream()
                .map(k -> new ApiKeyResponseDTO(
                        null, // secret hidden
                        k.getKeyId(),
                        k.getNickName()
                        //List.of(k.getScopes().split(","))
                ))
                .collect(Collectors.toList());
    }
    @Transactional
    public ApiKeyResponseDTO rotateApiKey(Long userId, String oldKeyId) {

        APIKey oldKey = apiKeyRepository.findByKeyId(oldKeyId)
                .orElseThrow(() -> new IllegalArgumentException("API key not found"));

        if (!(oldKey.getUser().getUserId()==userId)) {
            throw new SecurityException("Not your API key");
        }

        if (oldKey.getStatus() != APIKey.Status.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE keys can be rotated");
        }

        // Generate new key
        String newKeyId = ApiKeyGenerator.generateKeyId(8);
        String newSecret = ApiKeyGenerator.generateSecret(32);
        String newHash = ApiKeyGenerator.hashSecret(newSecret);

        Users user = oldKey.getUser();
        APIKey newKey = new APIKey();
        newKey.setUser(user);
        newKey.setKeyId(newKeyId);
        newKey.setSecretHash(newHash);
        newKey.setNickName(oldKey.getNickName() + "-rotated");
        newKey.setScopes(oldKey.getScopes());
        newKey.setStatus(APIKey.Status.ACTIVE);
        newKey.setRotatedFrom(oldKey.getId());

        apiKeyRepository.save(newKey);

        // Update old key
        oldKey.setStatus(APIKey.Status.ROTATING);
        oldKey.setRotationExpiresAt(LocalDateTime.now().plusDays(7)); // grace period

        apiKeyRepository.save(oldKey);

        return new ApiKeyResponseDTO(
                newKeyId + "." + newSecret,
                newKeyId,
                newKey.getNickName()
                //List.of(newKey.getScopes().split(","))
        );
    }
    
    @Transactional
    public void toggleApiKey(
            Long userId,
            Long apiKeyId,
            boolean active) {

        APIKey apiKey = apiKeyRepository
                .findByIdAndUserUserId(apiKeyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("API key not found"));

        apiKey.setActive(active);

        if (active) {
            apiKey.setStatus(APIKey.Status.ACTIVE);
        } else {
            apiKey.setStatus(APIKey.Status.REVOKED);
        }
    }
}
