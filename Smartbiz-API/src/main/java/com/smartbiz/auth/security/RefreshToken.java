package com.smartbiz.auth.security;

import com.smartbiz.business.entity.BusinessMembership;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    private UUID id;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_id", nullable = false)
    private BusinessMembership membership;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected RefreshToken() {
    }

    public RefreshToken(
            String tokenHash,
            BusinessMembership membership,
            Instant expiresAt
    ) {
        this.id = UUID.randomUUID();
        this.tokenHash = tokenHash;
        this.membership = membership;
        this.expiresAt = expiresAt;
        this.createdAt = Instant.now();
    }

    public BusinessMembership getMembership() {
        return membership;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void revoke() {
        this.revokedAt = Instant.now();
    }
}