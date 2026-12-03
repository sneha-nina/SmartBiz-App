package com.smartbiz.business.dto;

import java.time.Instant;
import java.util.UUID;

public record BusinessResponse(
        UUID businessId,
        String businessName,
        Instant createdAt
) {
}