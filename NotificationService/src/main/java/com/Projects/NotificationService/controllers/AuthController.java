package com.Projects.NotificationService.controllers;

import lombok.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.Projects.NotificationService.controllers.DTOs.*;
import com.Projects.NotificationService.entites.*;
import com.Projects.NotificationService.repositories.*;
import com.Projects.NotificationService.services.RefreshTokenService;
import com.Projects.NotificationService.services.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserAuthRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService _jwtService;
    private final RefreshTokenService refreshTokenService;
	@Value("${jwt.refresh-token-expiration}")
	private long refreshExpiration;
    @PostMapping("/register")
    public String register(@RequestBody RegisterRequestDTO request) {

        Users user = Users.builder()
                .userEmail(request.getEmail())
                .userPassword(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .userName(request.getName())
                .build();

        userRepository.save(user);

        return "User registered successfully";
    }

        @PostMapping("/login")
        public LoginResponseDTO login(@RequestBody LoginRequestDTO request) {

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            String role = authentication.getAuthorities()
                    .iterator().next().getAuthority();
            String accessToken = _jwtService.generateAccessToken(request.getEmail(), role);
            String refreshToken = _jwtService.generateRefreshToken(request.getEmail());
            
            refreshTokenService.saveRefreshToken(
            		refreshToken,
                    request.getEmail(),
                    refreshExpiration
            );
            
        return new LoginResponseDTO(accessToken, refreshToken);

//            return _jwtService.generateAccessToken(request.getEmail(), role);
        }
        
        @PostMapping("/refresh")
        public LoginResponseDTO refresh(@RequestParam String refreshToken) {
        RefreshToken storedToken =refreshTokenService.verifyRefreshToken(refreshToken);
        String email = storedToken.getEmail();
        if (!_jwtService.isTokenValid(refreshToken, email)) {
                throw new RuntimeException("Invalid refresh token");
            }
        Users user = userRepository.findByUserEmail(email)
                    .orElseThrow();
        String newAccessToken =_jwtService.generateAccessToken(email, "ROLE_" + user.getRole().name());
        
        return new LoginResponseDTO(newAccessToken, refreshToken);
        }
        
        @PostMapping("/logout")
        public String logout(@RequestParam String refreshToken) {
        refreshTokenService.revokeToken(refreshToken);
        return "Logged out successfully";
        }



    }


