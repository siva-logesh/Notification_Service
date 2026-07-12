package com.Projects.NotificationService.Utilities;

import java.security.SecureRandom;
import java.util.Base64;

public class ApiKeyGenerator {

    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder base64Encoder = Base64.getUrlEncoder().withoutPadding();

    public static String generateKeyId(int length) {
        byte[] bytes = new byte[length];
        secureRandom.nextBytes(bytes);
        return base64Encoder.encodeToString(bytes).substring(0, length);
    }

    public static String generateSecret(int length) {
        byte[] bytes = new byte[length];
        secureRandom.nextBytes(bytes);
        return base64Encoder.encodeToString(bytes).substring(0, length);
    }

    public static String hashSecret(String secret) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return bytesToHex(hashed);
        } catch (Exception e) {
            throw new RuntimeException("Error hashing API key secret", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
