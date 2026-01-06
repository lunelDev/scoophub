package com.scoophub.backend.domain.auth;

import com.scoophub.backend.global.security.HashUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repo;
    private final int expDays;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository repo,
            @Value("${app.jwt.refresh-token-exp-days}") int expDays
    ) {
        this.repo = repo;
        this.expDays = expDays;
    }

    public Issued issue(Long userId) {
        String raw = generateRawToken();
        String hash = HashUtil.sha256(raw);
        OffsetDateTime exp = OffsetDateTime.now().plusDays(expDays);

        repo.save(RefreshToken.issue(userId, hash, exp));
        return new Issued(raw, hash, exp);
    }

    public RotateResult verifyAndRotate(String rawToken) {
        String hash = HashUtil.sha256(rawToken);

        RefreshToken rt = repo.findByTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException("INVALID_REFRESH"));

        if (rt.isExpired() || rt.isRevoked()) {
            throw new IllegalArgumentException("INVALID_REFRESH");
        }

        // rotate: 기존 토큰 revoke + 새 토큰 발급
        Issued next = issue(rt.getUserId());
        rt.revoke(next.tokenHash());
        repo.save(rt);

        return new RotateResult(rt.getUserId(), next.rawToken());
    }

    private String generateRawToken() {
        byte[] bytes = new byte[48];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public record Issued(String rawToken, String tokenHash, OffsetDateTime expiresAt) {}
    public record RotateResult(Long userId, String newRawRefreshToken) {}

    public void revoke(String rawToken) {
        String hash = HashUtil.sha256(rawToken);

        RefreshToken rt = repo.findByTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException("INVALID_REFRESH"));

        if (!rt.isRevoked()) {
            rt.revoke(null);   // 로그아웃이므로 교체 토큰 없음
            repo.save(rt);
        }
    }

}
