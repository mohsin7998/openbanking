package com.openbanking.identity.api;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openbanking.identity.api.dto.IdentityResponse;
import com.openbanking.identity.api.dto.RegisterIdentityRequest;
import com.openbanking.identity.service.IdentityService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/identities")
public class IdentityController {

    private final IdentityService identityService;

    public IdentityController(IdentityService identityService) {
        this.identityService = identityService;
    }

    @PostMapping
    public ResponseEntity<IdentityResponse> registerIdentity(
            @Valid @RequestBody RegisterIdentityRequest request
    ) {

        IdentityResponse response =
                identityService.registerIdentity(request);

        URI location = URI.create(
                "/api/v1/identities/" + response.id()
        );

        return ResponseEntity
                .created(location)
                .body(response);
    }
}