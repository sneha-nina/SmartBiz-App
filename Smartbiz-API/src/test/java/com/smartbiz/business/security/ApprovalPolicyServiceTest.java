
package com.smartbiz.business.security;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ApprovalPolicyServiceTest {

    private final ApprovalPolicyService service =
            new ApprovalPolicyService();

    @Test
    void amountBelow5000DoesNotRequireThresholdApproval() {
        assertFalse(service.requiresAdminApproval(
                new BigDecimal("4999.99")
        ));
    }

    @Test
    void amountExactly5000DoesNotRequireThresholdApproval() {
        assertFalse(service.requiresAdminApproval(
                new BigDecimal("5000.00")
        ));
    }

    @Test
    void amountAbove5000RequiresAdminApproval() {
        assertTrue(service.requiresAdminApproval(
                new BigDecimal("5000.01")
        ));
    }

    @Test
    void negativeAmountIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.requiresAdminApproval(
                        new BigDecimal("-100.00")
                )
        );
    }

    @Test
    void nullAmountIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.requiresAdminApproval(null)
        );
    }
}
