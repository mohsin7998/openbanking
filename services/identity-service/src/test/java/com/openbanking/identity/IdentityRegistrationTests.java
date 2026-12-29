package com.openbanking.identity;

import com.openbanking.identity.api.dto.IdentityResponse;
import com.openbanking.identity.api.dto.RegisterIdentityRequest;
import com.openbanking.identity.domain.AccountStatus;
import com.openbanking.identity.exception.EmailAlreadyRegisteredException;
import com.openbanking.identity.repository.IdentityUserRepository;
import com.openbanking.identity.service.IdentityService;

import jakarta.validation.Validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class IdentityRegistrationTests {

    @Autowired
    private IdentityService identityService;

    @Autowired
    private IdentityUserRepository identityUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Validator validator;

    @BeforeEach
    void cleanDatabase() {
        identityUserRepository.deleteAll();
    }

    @Test
    void shouldRegisterNewIdentitySuccessfully() {

        RegisterIdentityRequest request =
                new RegisterIdentityRequest(
                        "customer@example.com",
                        "StrongPassword123!"
                );

        IdentityResponse response =
                identityService.registerIdentity(request);

        assertThat(response.id()).isNotNull();
        assertThat(response.email())
                .isEqualTo("customer@example.com");

        assertThat(response.accountStatus())
                .isEqualTo(AccountStatus.PENDING_VERIFICATION);

        assertThat(response.emailVerified()).isFalse();

        assertThat(response.createdAt()).isNotNull();

        assertThat(identityUserRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldStorePasswordAsBcryptHash() {

        String rawPassword = "StrongPassword123!";

        identityService.registerIdentity(
                new RegisterIdentityRequest(
                        "secure@example.com",
                        rawPassword
                )
        );

        var savedUser = identityUserRepository
                .findByEmailIgnoreCase("secure@example.com")
                .orElseThrow();

        assertThat(savedUser.getPasswordHash())
                .isNotEqualTo(rawPassword);

        assertThat(passwordEncoder.matches(
                rawPassword,
                savedUser.getPasswordHash()
        )).isTrue();
    }

    @Test
    void shouldRejectDuplicateEmailRegardlessOfCase() {

        identityService.registerIdentity(
                new RegisterIdentityRequest(
                        "customer@example.com",
                        "StrongPassword123!"
                )
        );

        assertThatThrownBy(() ->
                identityService.registerIdentity(
                        new RegisterIdentityRequest(
                                "CUSTOMER@example.com",
                                "AnotherPassword123!"
                        )
                )
        ).isInstanceOf(EmailAlreadyRegisteredException.class);

        assertThat(identityUserRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldRejectInvalidRegistrationInput() {

        RegisterIdentityRequest request =
                new RegisterIdentityRequest(
                        "invalid-email",
                        "short"
                );

        var violations = validator.validate(request);

        assertThat(violations).hasSize(2);
    }
}