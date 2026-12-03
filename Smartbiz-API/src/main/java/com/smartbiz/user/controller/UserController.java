
package com.smartbiz.user.controller;

import com.smartbiz.business.entity.BusinessMembership;
import com.smartbiz.business.repository.BusinessMembershipRepository;
import com.smartbiz.user.dto.UserProfileResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final BusinessMembershipRepository membershipRepository;

    public UserController(
            BusinessMembershipRepository membershipRepository
    ) {
        this.membershipRepository = membershipRepository;
    }

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());

        UUID businessId = UUID.fromString(
                jwt.getClaimAsString("businessId")
        );

        BusinessMembership membership = membershipRepository
                .findByUserIdAndBusinessId(userId, businessId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User business membership not found"
                        )
                );

        return new UserProfileResponse(
                membership.getUser().getId(),
                membership.getUser().getFullName(),
                membership.getUser().getEmail(),
                membership.getUser().getCreatedAt(),
                membership.getBusiness().getId(),
                membership.getBusiness().getName(),
                membership.getRole().name(),
                List.copyOf(jwt.getClaimAsStringList("authorities"))
        );
    }
}
