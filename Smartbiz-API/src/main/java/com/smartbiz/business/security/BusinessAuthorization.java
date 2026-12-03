
package com.smartbiz.business.security;

import com.smartbiz.business.entity.BusinessMembership;
import com.smartbiz.business.entity.BusinessMembership.Role;
import com.smartbiz.business.repository.BusinessMembershipRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("businessAuthorization")
public class BusinessAuthorization {

    private final BusinessMembershipRepository membershipRepository;
    private final RolePermissionService rolePermissionService;

    public BusinessAuthorization(
            BusinessMembershipRepository membershipRepository,
            RolePermissionService rolePermissionService
    ) {
        this.membershipRepository = membershipRepository;
        this.rolePermissionService = rolePermissionService;
    }

    public boolean hasAccess(UUID businessId) {

        UUID userId = getAuthenticatedUserId();

        if (userId == null || businessId == null) {
            return false;
        }

        return membershipRepository
                .findByUserIdAndBusinessId(userId, businessId)
                .isPresent();
    }

    public boolean hasRole(UUID businessId, String roleName) {

        UUID userId = getAuthenticatedUserId();

        if (userId == null || businessId == null || roleName == null) {
            return false;
        }

        try {
            Role requiredRole = Role.valueOf(roleName);

            return membershipRepository
                    .findByUserIdAndBusinessId(userId, businessId)
                    .map(membership ->
                            membership.getRole() == requiredRole
                    )
                    .orElse(false);

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    public boolean hasPermission(
            UUID businessId,
            String permissionName
    ) {

        UUID userId = getAuthenticatedUserId();

        if (userId == null || businessId == null || permissionName == null) {
            return false;
        }

        try {
            Permission permission = Permission.valueOf(permissionName);

            return membershipRepository
                    .findByUserIdAndBusinessId(userId, businessId)
                    .map(BusinessMembership::getRole)
                    .map(role ->
                            rolePermissionService.hasPermission(role, permission)
                    )
                    .orElse(false);

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private UUID getAuthenticatedUserId() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            return null;
        }

        String subject = jwtAuthentication.getToken().getSubject();

        if (subject == null || subject.isBlank()) {
            return null;
        }

        try {
            return UUID.fromString(subject);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
