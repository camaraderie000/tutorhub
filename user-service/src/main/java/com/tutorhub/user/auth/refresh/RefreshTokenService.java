package com.tutorhub.user.auth.refresh;

import com.tutorhub.user.config.JwtProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    public record Rotation(UUID userId, String refreshToken) {
    }

    private final RefreshTokenRepository repository;
    private final JwtProperties properties;

    public RefreshTokenService(RefreshTokenRepository repository, JwtProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional
    public String issue(UUID userId, UUID familyId) {
        String raw = generate();
        repository.save(new RefreshToken(userId, familyId, hash(raw), Instant.now().plus(properties.refreshTtl())));
        return raw;
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public Rotation rotate(String raw) {
        Instant now = Instant.now();
        RefreshToken token = repository.findByTokenHash(hash(raw)).orElseThrow(this::invalid);
        if (token.getRevokedAt() != null) {
            throw invalid();
        }
        if (token.getUsedAt() != null) {
            repository.revokeFamily(token.getFamilyId(), now);
            log.warn("Refresh token reuse detected, family {} revoked", token.getFamilyId());
            throw invalid();
        }
        if (token.getExpiresAt().isBefore(now)) {
            throw invalid();
        }
        token.markUsed(now);
        return new Rotation(token.getUserId(), issue(token.getUserId(), token.getFamilyId()));
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
    }

    private static String generate() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}