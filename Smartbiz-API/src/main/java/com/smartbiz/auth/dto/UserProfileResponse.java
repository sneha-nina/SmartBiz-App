
package com.smartbiz.user.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserProfileResponse(
        UUID userId,
        String fullName,
        String email,
        Instant createdAt,
        UUID businessId,
        String businessName,
        String role,
        List<String> authorities
) {}
