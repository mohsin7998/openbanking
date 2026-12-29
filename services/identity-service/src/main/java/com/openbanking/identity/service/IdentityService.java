package com.openbanking.identity.service;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.openbanking.identity.api.dto.IdentityResponse;
import com.openbanking.identity.api.dto.RegisterIdentityRequest;
import com.openbanking.identity.domain.IdentityUser;
import com.openbanking.identity.exception.EmailAlreadyRegisteredException;
import com.openbanking.identity.repository.IdentityUserRepository;

@Service
public class IdentityService {

    private final IdentityUserRepository identityUserRepository;
    private final PasswordEncoder passwordEncoder;

    public IdentityService(
            IdentityUserRepository identityUserRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.identityUserRepository = identityUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public IdentityResponse registerIdentity(
            RegisterIdentityRequest request
    ) {

        String normalizedEmail = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // First duplicate check
        if (identityUserRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException(normalizedEmail);
        }

        // Hash password before persistence
        String passwordHash = passwordEncoder.encode(request.password());

        IdentityUser identityUser = new IdentityUser(
                normalizedEmail,
                passwordHash
        );

        try {
            // Flush immediately to detect database unique-index violations
            IdentityUser savedUser =
                    identityUserRepository.saveAndFlush(identityUser);

            return IdentityResponse.from(savedUser);

        } catch (DataIntegrityViolationException exception) {

            // Handles concurrent registration attempts
            throw new EmailAlreadyRegisteredException(normalizedEmail);
        }
    }
}