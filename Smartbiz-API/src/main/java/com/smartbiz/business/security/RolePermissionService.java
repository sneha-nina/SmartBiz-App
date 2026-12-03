
package com.smartbiz.business.security;

import com.smartbiz.business.entity.BusinessMembership.Role;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Service
public class RolePermissionService {

    private static final Set<Permission> ADMIN_PERMISSIONS =
            EnumSet.allOf(Permission.class);

    private static final Set<Permission> ACCOUNTANT_PERMISSIONS =
            EnumSet.of(
                    Permission.BUSINESS_VIEW,
                    Permission.BUSINESS_SETTINGS_VIEW,

                    Permission.AUDIT_LOG_VIEW,

                    Permission.CUSTOMER_VIEW,
                    Permission.CUSTOMER_MANAGE,
                    Permission.QUOTATION_CREATE,
                    Permission.QUOTATION_APPROVE,
                    Permission.SALES_ORDER_CREATE,
                    Permission.INVOICE_DRAFT_CREATE,
                    Permission.INVOICE_POST,
                    Permission.SALES_RETURN_DRAFT_CREATE,
                    Permission.DISCOUNT_APPLY,

                    Permission.SUPPLIER_VIEW,
                    Permission.SUPPLIER_MANAGE,
                    Permission.PURCHASE_REQUEST_CREATE,
                    Permission.SUPPLIER_BILL_DRAFT_CREATE,
                    Permission.SUPPLIER_BILL_POST,
                    Permission.SUPPLIER_PAYMENT_CREATE,

                    Permission.INVENTORY_VIEW,
                    Permission.PRODUCT_MANAGE,
                    Permission.STOCK_RECEIPT_CREATE,
                    Permission.STOCK_ISSUE_CREATE,
                    Permission.INVENTORY_ADJUSTMENT_DRAFT_CREATE,
                    Permission.INVENTORY_VALUATION_VIEW,

                    Permission.CHART_OF_ACCOUNTS_VIEW,
                    Permission.CHART_OF_ACCOUNTS_MANAGE,
                    Permission.JOURNAL_VIEW,
                    Permission.JOURNAL_CREATE,
                    Permission.JOURNAL_POST,
                    Permission.ACCOUNTING_ADJUSTMENT_DRAFT_CREATE,
                    Permission.REVERSAL_DRAFT_CREATE,
                    Permission.FINANCIAL_REPORT_VIEW,

                    Permission.BANK_ACCOUNT_VIEW,
                    Permission.BANK_STATEMENT_IMPORT,
                    Permission.BANK_RECONCILIATION_MANAGE,

                    Permission.GST_INVOICE_CREATE,
                    Permission.GST_SUMMARY_VIEW,
                    Permission.GST_SETTINGS_VIEW,
                    Permission.TAX_REPORT_VIEW
            );

    private static final Set<Permission> EMPLOYEE_PERMISSIONS =
            EnumSet.of(
                    Permission.BUSINESS_VIEW,
                    Permission.AUDIT_LOG_VIEW_LIMITED,

                    Permission.CUSTOMER_VIEW,
                    Permission.CUSTOMER_MANAGE,
                    Permission.QUOTATION_CREATE,
                    Permission.SALES_ORDER_CREATE,
                    Permission.INVOICE_DRAFT_CREATE,
                    Permission.SALES_RETURN_DRAFT_CREATE,

                    Permission.SUPPLIER_VIEW,
                    Permission.PURCHASE_REQUEST_CREATE,

                    Permission.INVENTORY_VIEW,
                    Permission.STOCK_RECEIPT_CREATE,
                    Permission.STOCK_ISSUE_CREATE,
                    Permission.INVENTORY_ADJUSTMENT_DRAFT_CREATE
            );

    private static final Map<Role, Set<Permission>> ROLE_PERMISSIONS =
            Map.of(
                    Role.ADMIN, ADMIN_PERMISSIONS,
                    Role.ACCOUNTANT, ACCOUNTANT_PERMISSIONS,
                    Role.EMPLOYEE, EMPLOYEE_PERMISSIONS
            );

    public boolean hasPermission(Role role, Permission permission) {

        if (role == null || permission == null) {
            return false;
        }

        return ROLE_PERMISSIONS
                .getOrDefault(role, Set.of())
                .contains(permission);
    }

    public Set<Permission> getPermissions(Role role) {

        if (role == null) {
            return Set.of();
        }

        return Set.copyOf(
                ROLE_PERMISSIONS.getOrDefault(role, Set.of())
        );
    }
}
