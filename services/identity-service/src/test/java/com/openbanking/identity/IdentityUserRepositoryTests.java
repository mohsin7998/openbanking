package com.openbanking.identity;

import com.openbanking.identity.domain.IdentityUser;
import com.openbanking.identity.repository.IdentityUserRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class IdentityUserRepositoryTests {

    @Autowired
    private IdentityUserRepository repository;

    @Test
    void shouldPersistIdentityUser() {

        IdentityUser user = new IdentityUser(
                "integration-test@example.com",
                "$2a$12$test-placeholder-hash"
        );

        IdentityUser saved = repository.saveAndFlush(user);

        assertNotNull(saved.getId());

        assertEquals(
                "integration-test@example.com",
                saved.getEmail()
        );

        assertNotNull(saved.getCreatedAt());

        assertNotNull(saved.getUpdatedAt());

        assertFalse(saved.isEmailVerified());

        assertEquals(
                "PENDING_VERIFICATION",
                saved.getAccountStatus().name()
        );
    }

    @Test
    void shouldFindIdentityUserByEmailIgnoringCase() {

        IdentityUser user = new IdentityUser(
                "CaseTest@example.com",
                "$2a$12$test-placeholder-hash"
        );

        repository.saveAndFlush(user);

        assertTrue(
                repository.existsByEmailIgnoreCase(
                        "casetest@example.com"
                )
        );
    }
}