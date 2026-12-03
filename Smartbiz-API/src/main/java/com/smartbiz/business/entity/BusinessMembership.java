package com.smartbiz.business.entity;
import com.smartbiz.user.entity.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "business_memberships",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_business_membership",
                columnNames = {"user_id", "business_id"}
        )
)
public class BusinessMembership {
    public enum Role {
        ADMIN,
        ACCOUNTANT,
        EMPLOYEE
    }

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected BusinessMembership() {
    }

    public BusinessMembership(User user, Business business, Role role) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.business = business;
        this.role = role;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Business getBusiness() {
        return business;
    }

    public Role getRole() {
        return role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
