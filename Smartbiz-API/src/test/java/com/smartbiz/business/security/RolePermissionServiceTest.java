
package com.smartbiz.business.security;

import com.smartbiz.business.entity.BusinessMembership.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RolePermissionServiceTest {

    private final RolePermissionService service =
            new RolePermissionService();

    @Test
    void adminShouldHaveAllPermissions() {

        for (Permission permission : Permission.values()) {
            assertTrue(
                    service.hasPermission(Role.ADMIN, permission),
                    "ADMIN should have " + permission
            );
        }
    }

    @Test
    void accountantShouldHaveAccountingPermissions() {

        assertTrue(service.hasPermission(
                Role.ACCOUNTANT, Permission.INVOICE_POST
        ));

        assertTrue(service.hasPermission(
                Role.ACCOUNTANT, Permission.JOURNAL_POST
        ));

        assertTrue(service.hasPermission(
                Role.ACCOUNTANT, Permission.FINANCIAL_REPORT_VIEW
        ));
    }

    @Test
    void accountantShouldNotManageBusinessSettingsOrApproveRefunds() {

        assertFalse(service.hasPermission(
                Role.ACCOUNTANT, Permission.BUSINESS_SETTINGS_MANAGE
        ));

        assertFalse(service.hasPermission(
                Role.ACCOUNTANT, Permission.REFUND_APPROVE
        ));

        assertFalse(service.hasPermission(
                Role.ACCOUNTANT, Permission.USER_MANAGE
        ));
    }

    @Test
    void employeeShouldOnlyCreateInvoiceDrafts() {

        assertTrue(service.hasPermission(
                Role.EMPLOYEE, Permission.INVOICE_DRAFT_CREATE
        ));

        assertFalse(service.hasPermission(
                Role.EMPLOYEE, Permission.INVOICE_POST
        ));
    }

    @Test
    void employeeShouldNotApproveRestrictedTransactions() {

        assertFalse(service.hasPermission(
                Role.EMPLOYEE, Permission.REFUND_APPROVE
        ));

        assertFalse(service.hasPermission(
                Role.EMPLOYEE, Permission.INVENTORY_ADJUSTMENT_APPROVE
        ));

        assertFalse(service.hasPermission(
                Role.EMPLOYEE, Permission.JOURNAL_POST
        ));
    }
}
