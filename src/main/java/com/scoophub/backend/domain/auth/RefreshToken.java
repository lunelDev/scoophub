package com.scoophub.backend.domain.auth;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

import static lombok.AccessLevel.PROTECTED;

@Getter
@NoArgsConstructor(access = PROTECTED)
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="user_id", nullable = false)
    private Long userId;

    @Column(name="token_hash", nullable = false, unique = true, length = 255)
    private String tokenHash;

    @Column(name="expires_at", nullable = false)
    private OffsetDateTime expiresAt;

    @Column(nullable = false)
    private boolean revoked;

    @Column(name="created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name="replaced_by_token_hash", length = 255)
    private String replacedByTokenHash;

    public static RefreshToken issue(Long userId, String tokenHash, OffsetDateTime expiresAt) {
        RefreshToken rt = new RefreshToken();
        rt.userId = userId;
        rt.tokenHash = tokenHash;
        rt.expiresAt = expiresAt;
        rt.revoked = false;
        rt.createdAt = OffsetDateTime.now();
        return rt;
    }

    public void revoke(String replacedByTokenHash) {
        this.revoked = true;
        this.replacedByTokenHash = replacedByTokenHash;
    }

    public boolean isExpired() {
        return expiresAt.isBefore(OffsetDateTime.now());
    }
}
