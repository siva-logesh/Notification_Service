package com.Projects.NotificationService.services;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.util.Date;

@Service
public class JwtService {
	
	@Value("${jwt.secret}")
	private String secret;
	@Value("${jwt.access-token-expiration}")
	private long accessExpiration;
	@Value("${jwt.refresh-token-expiration}")
	private long refreshExpiration;


//	    private final String SECRET_KEY =
//	            "mysecretkeymysecretkeymysecretkeymysecretkey"; // minimum 32 chars
	
		public String generateAccessToken(String email, String role) {
			return buildToken(email, role, accessExpiration);
		}
		public String generateRefreshToken(String email) {
			return buildToken(email, null, refreshExpiration);
		}
		private String buildToken(String email, String role, long expiration) {
			JwtBuilder builder = Jwts.builder()
					.setSubject(email)
					.setIssuedAt(new Date())
					.setExpiration(new Date(System.currentTimeMillis() + expiration));
			if (role != null) {
				builder.claim("role", role);
			}
			return builder
					.signWith(getSignInKey(), SignatureAlgorithm.HS256)
					.compact();
		}


	    private Key getSignInKey() {
	        return Keys.hmacShaKeyFor(secret.getBytes());
	    }

//	    public String generateToken(String email, String role) {
//
//	        return Jwts.builder()
//	                .setSubject(email)
//	                .claim("role", role)
//	                .setIssuedAt(new Date())
//	                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 hour
//	                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
//	                .compact();
//	    }
	    public String extractEmail(String token) {
	        return extractAllClaims(token).getSubject();
	    }

	    public String extractRole(String token) {
	        return extractAllClaims(token).get("role", String.class);
	    }

	    private Claims extractAllClaims(String token) {
	        return Jwts.parserBuilder()
	                .setSigningKey(getSignInKey())
	                .build()
	                .parseClaimsJws(token)
	                .getBody();
	    }

	    public boolean isTokenValid(String token, String email) {
	        String extractedEmail = extractEmail(token);
	        return extractedEmail.equals(email) && !isTokenExpired(token);
	    }

	    private boolean isTokenExpired(String token) {
	        return extractAllClaims(token)
	                .getExpiration()
	                .before(new Date());
	    }

	}
