package com.spacecoder.auth.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

@Component
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${spacecoder.jwt.secret}")
    private String jwtSecret;

    @Value("${spacecoder.jwt.expiration-ms}")
    private long jwtExpirationMs;

    public String generateJwtToken(String username, Long userId, List<String> roles) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(jwtExpirationMs);

        try {
            Map<String, Object> header = new LinkedHashMap<>();
            header.put("alg", "HS256");
            header.put("typ", "JWT");

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", username);
            payload.put("userId", userId);
            payload.put("roles", roles);
            payload.put("iat", now.getEpochSecond());
            payload.put("exp", expiry.getEpochSecond());

            String encodedHeader = base64UrlEncode(objectMapper.writeValueAsBytes(header));
            String encodedPayload = base64UrlEncode(objectMapper.writeValueAsBytes(payload));

            String content = encodedHeader + "." + encodedPayload;
            String signature = sign(content, jwtSecret);

            return content + "." + signature;
        } catch (Exception e) {
            logger.error("Failed to generate JWT token: {}", e.getMessage());
            throw new RuntimeException("Could not generate token", e);
        }
    }

    public String getUsernameFromJwtToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return null;
            }
            byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            JsonNode node = objectMapper.readTree(payloadBytes);
            return node.has("sub") ? node.get("sub").asText() : null;
        } catch (Exception e) {
            logger.error("Error reading username from token: {}", e.getMessage());
            return null;
        }
    }

    public boolean validateJwtToken(String authToken) {
        try {
            String[] parts = authToken.split("\\.");
            if (parts.length != 3) {
                logger.error("Invalid JWT token format");
                return false;
            }

            String content = parts[0] + "." + parts[1];
            String expectedSignature = sign(content, jwtSecret);

            if (!MessageDigest.isEqual(parts[2].getBytes(StandardCharsets.UTF_8), expectedSignature.getBytes(StandardCharsets.UTF_8))) {
                logger.error("JWT signature does not match");
                return false;
            }

            byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            JsonNode node = objectMapper.readTree(payloadBytes);
            if (node.has("exp")) {
                long exp = node.get("exp").asLong();
                if (Instant.now().getEpochSecond() > exp) {
                    logger.error("JWT token has expired");
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            logger.error("JWT token validation error: {}", e.getMessage());
        }
        return false;
    }

    private String sign(String data, String secret) throws Exception {
        Mac hmacSha256 = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        hmacSha256.init(secretKey);
        byte[] hash = hmacSha256.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return base64UrlEncode(hash);
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
