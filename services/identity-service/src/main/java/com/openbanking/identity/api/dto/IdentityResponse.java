package com.openbanking.identity.api.dto;

import java.time.Instant;
import java.util.UUID;

import com.openbanking.identity.domain.AccountStatus;
import com.openbanking.identity.domain.IdentityUser;

public record IdentityResponse(

        UUID id,
        String email,
        AccountStatus accountStatus,
        boolean emailVerified,
        Instant createdAt

) {

    public static IdentityResponse from(IdentityUser user) {

        return new IdentityResponse(
                user.getId(),
                user.getEmail(),
                user.getAccountStatus(),
                user.isEmailVerified(),
                user.getCreatedAt()
        );
    }
}