package com.CampusFlow.CampusFlow.security;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private final SecretKey signingKey;
    private final SecretKey encryptionKey;
    private final long expiration;

    private final Map<String, Long> revokedTokens = new ConcurrentHashMap<>();

    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expiration}") long expiration) {

        byte[] key = Decoders.BASE64.decode(secret);
        if (key.length != 64 || expiration <= 0) {
            throw new IllegalArgumentException("JWT_SECRET must contain 64 random bytes encoded in Base64 and expiration must be positive");
        }

        signingKey = Keys.hmacShaKeyFor(Arrays.copyOfRange(key, 0, 32));
        encryptionKey = new SecretKeySpec(Arrays.copyOfRange(key, 32, 64), "AES");
        this.expiration = expiration;
    }

    public String generateToken(Integer userId) {

        Date now = new Date();

        String signedToken = Jwts.builder()
                .subject(userId.toString())
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();

        return Jwts.builder()
                .content(signedToken.getBytes(StandardCharsets.UTF_8), "application/jwt")
                .encryptWith(encryptionKey, Jwts.ENC.A256GCM)
                .compact();
    }

    private Claims readClaims(String token) {

        byte[] signedToken = Jwts.parser()
                .decryptWith(encryptionKey)
                .build()
                .parseEncryptedContent(token)
                .getPayload();

        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(new String(signedToken, StandardCharsets.UTF_8))
                .getPayload();

        if (claims.getId() == null || claims.getExpiration() == null) {
            throw new JwtException("Invalid token");
        }

        return claims;
    }

    public Integer extractUserId(String token) {

        Claims claims = readClaims(token);
        long now = System.currentTimeMillis();

        revokedTokens.entrySet().removeIf(entry -> entry.getValue() <= now);

        if (revokedTokens.containsKey(claims.getId())) {
            throw new JwtException("Token has been revoked");
        }

        return Integer.valueOf(claims.getSubject());
    }

    public void revokeToken(String token) {
        Claims claims = readClaims(token);
        revokedTokens.put(claims.getId(), claims.getExpiration().getTime());
    }
}
