package com.smartbiz.auth.dto;

import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UUID userId,
        String fullName,
        String email,
        UUID businessId,
        String businessName,
        String role
) {}