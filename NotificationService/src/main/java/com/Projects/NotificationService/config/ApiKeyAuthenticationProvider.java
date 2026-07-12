package com.Projects.NotificationService.config;

import com.Projects.NotificationService.entites.*;
import com.Projects.NotificationService.Utilities.*;
import com.Projects.NotificationService.repositories.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ApiKeyAuthenticationProvider implements AuthenticationProvider {

    private final APIKeyRepository apiKeyRepository;
    private static final Logger log = LoggerFactory.getLogger(ApiKeyAuthenticationProvider.class);

    public ApiKeyAuthenticationProvider(APIKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
    }

    @Override
    public ApiKeyAuthenticationToken authenticate(org.springframework.security.core.Authentication authentication) {

        String rawKey = (String) authentication.getCredentials();

        if (rawKey == null || !rawKey.contains(".")) {
            throw new BadCredentialsException("Invalid API Key format");
        }

        String[] parts = rawKey.split("\\.");
        String keyId = parts[0];
        String secret = parts[1];

        APIKey apiKey = apiKeyRepository.findByKeyId(keyId)
                .orElseThrow(() -> new BadCredentialsException("Invalid API Key"));

        // 1. Check status
        if (apiKey.getStatus() != APIKey.Status.ACTIVE) {
            throw new BadCredentialsException("API key revoked");
        }

        // 2. Check expiry
        if (apiKey.getExpiresAt() != null &&
                apiKey.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadCredentialsException("API key expired");
        }

        // 3. Validate secret
        String hashedInput = ApiKeyGenerator.hashSecret(secret);

        if (!constantTimeEquals(hashedInput, apiKey.getSecretHash())) {
        	log.warn("Invalid API key attempt: keyId={}", keyId);

            throw new BadCredentialsException("Invalid API Key");
        }
        if (apiKey.getStatus() == APIKey.Status.REVOKED) {
            throw new BadCredentialsException("API key revoked");
        }

        if (apiKey.getStatus() == APIKey.Status.ROTATING) {
            if (apiKey.getRotationExpiresAt() == null ||
                apiKey.getRotationExpiresAt().isBefore(LocalDateTime.now())) {
                throw new BadCredentialsException("Rotated key expired");
            }
        }

        // 4. Convert scopes → authorities
        var authorities = Arrays.stream(apiKey.getScopes().split(","))
                .map(scope -> "SCOPE_" + scope)
                .map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        apiKeyRepository.updateLastUsedAt(apiKey.getId(), LocalDateTime.now());
        
        HttpServletRequest request =
        	    (HttpServletRequest) authentication.getDetails();
        	String path = request.getRequestURI();// need to learn this

        log.info("API Key used: keyId={}, userId={}, endpoint={}",
                apiKey.getKeyId(),
                apiKey.getUser().getUserId(),
                path
                );

        return new ApiKeyAuthenticationToken(
                apiKey.getUser(), // principal
                keyId,
                authorities
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return ApiKeyAuthenticationToken.class.isAssignableFrom(authentication);
    }

    // constant-time comparison
    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;

        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
    @Scheduled(fixedRate = 3600000) // every hour
    @Transactional
    public void revokeExpiredRotatingKeys() {
        List<APIKey> keys = apiKeyRepository.findAll();

        LocalDateTime now = LocalDateTime.now();

        for (APIKey key : keys) {
            if (key.getStatus() == APIKey.Status.ROTATING &&
                key.getRotationExpiresAt() != null &&
                key.getRotationExpiresAt().isBefore(now)) {

                key.setStatus(APIKey.Status.REVOKED);
            }
        }

        apiKeyRepository.saveAll(keys);
    }
}

