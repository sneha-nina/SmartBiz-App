
package com.smartbiz.business.security;

import com.smartbiz.business.entity.BusinessMembership;
import com.smartbiz.business.entity.BusinessMembership.Role;
import com.smartbiz.business.repository.BusinessMembershipRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BusinessAuthorizationTest {

    private BusinessMembershipRepository membershipRepository;
    private RolePermissionService permissionService;
    private BusinessAuthorization authorization;

    private final UUID userId =
            UUID.fromString("11111111-1111-1111-1111-111111111111");

    private final UUID businessId =
            UUID.fromString("22222222-2222-2222-2222-222222222222");

    @BeforeEach
    void setUp() {

        membershipRepository =
                mock(BusinessMembershipRepository.class);

        permissionService = new RolePermissionService();

        authorization = new BusinessAuthorization(
                membershipRepository,
                permissionService
        );

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(userId.toString())
                .claim("businessId", businessId.toString())
                .build();

        JwtAuthenticationToken authentication =
                new JwtAuthenticationToken(jwt);

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void userCanAccessOwnBusiness() {

        BusinessMembership membership =
                mock(BusinessMembership.class);

        when(membershipRepository.findByUserIdAndBusinessId(
                userId, businessId
        )).thenReturn(Optional.of(membership));

        assertTrue(authorization.hasAccess(businessId));

        verify(membershipRepository)
                .findByUserIdAndBusinessId(userId, businessId);
    }

    @Test
    void userCannotAccessAnotherBusiness() {

        UUID anotherBusinessId = UUID.randomUUID();

        when(membershipRepository.findByUserIdAndBusinessId(
                userId, anotherBusinessId
        )).thenReturn(Optional.empty());

        assertFalse(authorization.hasAccess(anotherBusinessId));
    }

    @Test
    void adminCanApproveRefund() {

        BusinessMembership membership =
                mock(BusinessMembership.class);

        when(membership.getRole()).thenReturn(Role.ADMIN);

        when(membershipRepository.findByUserIdAndBusinessId(
                userId, businessId
        )).thenReturn(Optional.of(membership));

        assertTrue(authorization.hasPermission(
                businessId, "REFUND_APPROVE"
        ));
    }

    @Test
    void accountantCannotApproveRefund() {

        BusinessMembership membership =
                mock(BusinessMembership.class);

        when(membership.getRole()).thenReturn(Role.ACCOUNTANT);

        when(membershipRepository.findByUserIdAndBusinessId(
                userId, businessId
        )).thenReturn(Optional.of(membership));

        assertFalse(authorization.hasPermission(
                businessId, "REFUND_APPROVE"
        ));
    }

    @Test
    void employeeCannotPostInvoices() {

        BusinessMembership membership =
                mock(BusinessMembership.class);

        when(membership.getRole()).thenReturn(Role.EMPLOYEE);

        when(membershipRepository.findByUserIdAndBusinessId(
                userId, businessId
        )).thenReturn(Optional.of(membership));

        assertFalse(authorization.hasPermission(
                businessId, "INVOICE_POST"
        ));

        assertTrue(authorization.hasPermission(
                businessId, "INVOICE_DRAFT_CREATE"
        ));
    }

    @Test
    void permissionChangesWhenDatabaseRoleChanges() {

        BusinessMembership membership =
                mock(BusinessMembership.class);

        when(membership.getRole())
                .thenReturn(Role.EMPLOYEE)
                .thenReturn(Role.ADMIN);

        when(membershipRepository.findByUserIdAndBusinessId(
                userId, businessId
        )).thenReturn(Optional.of(membership));

        assertFalse(authorization.hasPermission(
                businessId, "REFUND_APPROVE"
        ));

        assertTrue(authorization.hasPermission(
                businessId, "REFUND_APPROVE"
        ));
    }

    @Test
    void unauthenticatedUserCannotAccessBusiness() {

        SecurityContextHolder.clearContext();

        assertFalse(authorization.hasAccess(businessId));
    }
}
