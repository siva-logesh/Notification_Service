package com.Projects.NotificationService.services;

import com.Projects.NotificationService.controllers.DTOs.*;
import lombok.*;
import org.springframework.security.authentication.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
	private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
public LoginResponseDTO login(LoginRequestDTO request) {
var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
String role = authentication.getAuthorities()
                .iterator().next().getAuthority();
String accessToken =
                jwtService.generateAccessToken(request.getEmail(), role);
String refreshToken =
                jwtService.generateRefreshToken(request.getEmail());
refreshTokenService.saveRefreshToken(
                refreshToken,
                request.getEmail(),
                604800000L
        );
return new LoginResponseDTO(accessToken, refreshToken);
    }


}