
package com.smartbiz.business.repository;

import com.smartbiz.business.entity.BusinessMembership;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BusinessMembershipRepository
        extends JpaRepository<BusinessMembership, UUID> {

    Optional<BusinessMembership> findFirstByUserIdOrderByCreatedAtAsc(
            UUID userId
    );

    @EntityGraph(attributePaths = {"user", "business"})
    Optional<BusinessMembership> findByUserIdAndBusinessId(
            UUID userId,
            UUID businessId
    );
}
