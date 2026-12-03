CREATE TABLE app_users (
                           id UUID PRIMARY KEY,
                           full_name VARCHAR(120) NOT NULL,
                           email VARCHAR(255) NOT NULL,
                           password_hash VARCHAR(255) NOT NULL,
                           created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uk_app_users_email
    ON app_users (LOWER(email));

CREATE TABLE businesses (
                            id UUID PRIMARY KEY,
                            name VARCHAR(150) NOT NULL,
                            created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE business_memberships (
                                      id UUID PRIMARY KEY,
                                      user_id UUID NOT NULL REFERENCES app_users(id),
                                      business_id UUID NOT NULL REFERENCES businesses(id),
                                      role VARCHAR(30) NOT NULL,
                                      created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                      CONSTRAINT uk_business_membership UNIQUE (user_id, business_id),
                                      CONSTRAINT chk_membership_role
                                          CHECK (role IN ('ADMIN', 'ACCOUNTANT', 'EMPLOYEE'))
);

CREATE TABLE refresh_tokens (
                                id UUID PRIMARY KEY,
                                token_hash VARCHAR(64) NOT NULL UNIQUE,
                                membership_id UUID NOT NULL REFERENCES business_memberships(id),
                                expires_at TIMESTAMPTZ NOT NULL,
                                revoked_at TIMESTAMPTZ,
                                created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_memberships_user
    ON business_memberships(user_id);

CREATE INDEX idx_memberships_business
    ON business_memberships(business_id);

CREATE INDEX idx_refresh_tokens_membership
    ON refresh_tokens(membership_id);