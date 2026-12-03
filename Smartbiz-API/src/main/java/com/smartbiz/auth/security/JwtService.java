package com.smartbiz.auth.security;

import com.smartbiz.business.entity.BusinessMembership;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long accessTokenMinutes;

    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${app.security.jwt.access-token-minutes}") long accessTokenMinutes
    ) {
        this.jwtEncoder = jwtEncoder;
        this.accessTokenMinutes = accessTokenMinutes;
    }

    public String generateAccessToken(BusinessMembership membership) {

        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(accessTokenMinutes * 60);

        var claims = JwtClaimsSet.builder()
                .issuer("smartbiz-api")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(membership.getUser().getId().toString())
                .claim(
                        "businessId",
                        membership.getBusiness().getId().toString()
                )
                .claim(
                        "authorities",
                        List.of("ROLE_" + membership.getRole().name())
                )
                .build();

        var headers = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(headers, claims)
        ).getTokenValue();
    }

    public long getAccessTokenLifetimeSeconds() {
        return accessTokenMinutes * 60;
    }
}