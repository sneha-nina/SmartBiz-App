package com.smartbiz.auth.security;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, UUID> {

    // Used during refresh to prevent concurrent token reuse.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT token
        FROM RefreshToken token
        WHERE token.tokenHash = :tokenHash
          AND token.revokedAt IS NULL
        """)
    Optional<RefreshToken> findActiveTokenForUpdate(
            @Param("tokenHash") String tokenHash
    );

    // Used during logout to find and revoke an active token.
    Optional<RefreshToken> findByTokenHashAndRevokedAtIsNull(
            String tokenHash
    );
    @Modifying
    @Query("""
    UPDATE RefreshToken token
    SET token.revokedAt = CURRENT_TIMESTAMP
    WHERE token.membership.user.id = :userId
      AND token.revokedAt IS NULL
    """)
    int revokeAllActiveTokensForUser(
            @Param("userId") UUID userId
    );
}