package com.eventbooking.service;

import com.eventbooking.entity.RefreshToken;
import com.eventbooking.entity.User;
import com.eventbooking.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshExpirationMs;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               @Value("${app.jwt.refresh-expiration-ms:604800000}") long refreshExpirationMs) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    @Transactional
    public RefreshToken create(User user) {
        // Revoke all existing tokens for this user before issuing a new one
        refreshTokenRepository.deleteByUserId(user.getId());

        RefreshToken token = new RefreshToken();
        token.setToken(UUID.randomUUID().toString());
        token.setUser(user);
        token.setExpiresAt(Instant.now().plusMillis(refreshExpirationMs));
        return refreshTokenRepository.save(token);
    }

    public RefreshToken verify(String rawToken) {
        return refreshTokenRepository.findByToken(rawToken)
                .filter(t -> !t.isExpired())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token is invalid or expired"));
    }

    @Transactional
    public void revoke(String rawToken) {
        refreshTokenRepository.findByToken(rawToken)
                .ifPresent(refreshTokenRepository::delete);
    }
}
