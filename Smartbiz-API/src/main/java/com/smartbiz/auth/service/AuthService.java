
package com.smartbiz.auth.service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import com.smartbiz.auth.dto.ChangePasswordRequest;
import java.util.UUID;

import com.smartbiz.auth.dto.*;
import com.smartbiz.auth.security.*;
import com.smartbiz.business.entity.*;
import com.smartbiz.business.repository.*;
import com.smartbiz.user.entity.User;
import com.smartbiz.user.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final BusinessMembershipRepository membershipRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long refreshTokenDays;

    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserRepository userRepository,
            BusinessRepository businessRepository,
            BusinessMembershipRepository membershipRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.security.jwt.refresh-token-days}") long refreshTokenDays
    ) {
        this.userRepository = userRepository;
        this.businessRepository = businessRepository;
        this.membershipRepository = membershipRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenDays = refreshTokenDays;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalStateException(
                    "An account with this email already exists"
            );
        }

        User user = new User(
                request.fullName().trim(),
                email,
                passwordEncoder.encode(request.password())
        );

        userRepository.save(user);

        Business business = new Business(request.businessName());
        businessRepository.save(business);

        BusinessMembership membership = new BusinessMembership(
                user,
                business,
                BusinessMembership.Role.ADMIN
        );

        membershipRepository.save(membership);

        return createAuthResponse(membership);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmailIgnoreCase(
                request.email().trim()
        ).orElseThrow(() ->
                new BadCredentialsException("Invalid email or password")
        );

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {
            throw new BadCredentialsException("Invalid email or password");
        }

        BusinessMembership membership =
                membershipRepository.findFirstByUserIdOrderByCreatedAtAsc(
                        user.getId()
                ).orElseThrow(() ->
                        new BadCredentialsException(
                                "No active business membership"
                        )
                );

        return createAuthResponse(membership);
    }
    @Transactional
    public void changePassword(ChangePasswordRequest request) {

        // 1. Get the authenticated user's JWT
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new BadCredentialsException("Authentication required");
        }

        // 2. Extract the user ID from the JWT subject
        UUID userId;

        try {
            userId = UUID.fromString(
                    jwtAuthentication.getToken().getSubject()
            );
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BadCredentialsException("Invalid authentication");
        }

        // 3. Retrieve the authenticated user
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid authentication")
                );

        // 4. Verify the current password
        if (!passwordEncoder.matches(
                request.currentPassword(),
                user.getPasswordHash()
        )) {
            throw new BadCredentialsException("Current password is incorrect");
        }

        // 5. Prevent changing to the same password
        if (passwordEncoder.matches(
                request.newPassword(),
                user.getPasswordHash()
        )) {
            throw new IllegalArgumentException(
                    "New password must be different from the current password"
            );
        }

        // 6. Encode and update the new password
        String newPasswordHash =
                passwordEncoder.encode(request.newPassword());

        user.updatePasswordHash(newPasswordHash);

        // 7. Revoke all active refresh tokens across all memberships
        refreshTokenRepository.revokeAllActiveTokensForUser(userId);
    }
    @Transactional
    public AuthResponse refresh(RefreshRequest request) {

        String tokenHash = hashToken(request.refreshToken());

        RefreshToken oldToken = refreshTokenRepository
                .findActiveTokenForUpdate(tokenHash)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid refresh token")
                );

        if (!oldToken.getExpiresAt().isAfter(Instant.now())) {
            throw new BadCredentialsException("Refresh token has expired");
        }

        BusinessMembership membership = oldToken.getMembership();

        // Revoke the old token and issue a replacement.
        oldToken.revoke();

        return createAuthResponse(membership);
    }

    @Transactional
    public void logout(RefreshRequest request) {

        String tokenHash = hashToken(request.refreshToken());

        refreshTokenRepository
                .findByTokenHashAndRevokedAtIsNull(tokenHash)
                .ifPresent(RefreshToken::revoke);
    }

    private AuthResponse createAuthResponse(
            BusinessMembership membership
    ) {

        String accessToken =
                jwtService.generateAccessToken(membership);

        String rawRefreshToken = generateRefreshToken();

        String refreshTokenHash = hashToken(rawRefreshToken);

        Instant expiresAt = Instant.now().plus(
                refreshTokenDays,
                ChronoUnit.DAYS
        );

        RefreshToken refreshToken = new RefreshToken(
                refreshTokenHash,
                membership,
                expiresAt
        );

        refreshTokenRepository.save(refreshToken);

        User user = membership.getUser();
        Business business = membership.getBusiness();

        return new AuthResponse(
                accessToken,
                rawRefreshToken,
                "Bearer",
                jwtService.getAccessTokenLifetimeSeconds(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                business.getId(),
                business.getName(),
                membership.getRole().name()
        );
    }

    private String generateRefreshToken() {

        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to process refresh token",
                    exception
            );
        }
    }
}
