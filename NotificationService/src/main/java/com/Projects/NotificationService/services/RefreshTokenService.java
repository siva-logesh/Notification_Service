package com.Projects.NotificationService.services;

import com.Projects.NotificationService.entites.*;
import com.Projects.NotificationService.exceptions.*;
import com.Projects.NotificationService.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

	private final RefreshTokenRepository refreshTokenRepository;
	public RefreshToken saveRefreshToken(String token, String email, long expiryMillis) {
	RefreshToken refreshToken = RefreshToken.builder()
	                .token(token)
	                .email(email)
	                .expiryDate(Instant.now().plusMillis(expiryMillis))
	                .revoked(false)
	                .build();
	return refreshTokenRepository.save(refreshToken);
	    }
	public RefreshToken verifyRefreshToken(String token) {
	RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
	                .orElseThrow(() -> new AuthExceptions("Refresh token not found"));
	if (refreshToken.isRevoked()) {
	            throw new AuthExceptions("Refresh token revoked");
	        }
	if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
	            throw new AuthExceptions("Refresh token expired");
	        }
	return refreshToken;
	    }
	public void revokeToken(String token) {
	        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
	                .orElseThrow(() -> new AuthExceptions("Refresh token not found"));
	refreshToken.setRevoked(true);
	        refreshTokenRepository.save(refreshToken);
	    }
}




