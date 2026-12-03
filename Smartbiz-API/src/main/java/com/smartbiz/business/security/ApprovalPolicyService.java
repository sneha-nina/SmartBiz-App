
package com.smartbiz.business.security;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ApprovalPolicyService {

    private static final BigDecimal APPROVAL_THRESHOLD =
            new BigDecimal("5000.00");

    public boolean requiresAdminApproval(BigDecimal amount) {

        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Transaction amount must be non-negative"
            );
        }

        return amount.compareTo(APPROVAL_THRESHOLD) > 0;
    }
}
