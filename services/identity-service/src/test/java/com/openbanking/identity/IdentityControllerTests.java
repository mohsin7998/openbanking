package com.openbanking.identity;

import com.openbanking.identity.repository.IdentityUserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class IdentityControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IdentityUserRepository identityUserRepository;

    @BeforeEach
    void cleanDatabase() {
        identityUserRepository.deleteAll();
    }

    @Test
    void shouldReturn201WhenRegistrationIsSuccessful() throws Exception {

        String request = """
                {
                    "email": "http@example.com",
                    "password": "StrongPassword123!"
                }
                """;

        mockMvc.perform(post("/api/v1/identities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email")
                        .value("http@example.com"))
                .andExpect(jsonPath("$.accountStatus")
                        .value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$.emailVerified")
                        .value(false))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void shouldReturn409WhenEmailAlreadyExists() throws Exception {

        String request = """
                {
                    "email": "duplicate@example.com",
                    "password": "StrongPassword123!"
                }
                """;

        mockMvc.perform(post("/api/v1/identities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        String duplicateRequest = """
                {
                    "email": "DUPLICATE@example.com",
                    "password": "AnotherPassword123!"
                }
                """;

        mockMvc.perform(post("/api/v1/identities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateRequest))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldReturn400WhenEmailIsInvalid() throws Exception {

        String request = """
                {
                    "email": "invalid-email",
                    "password": "StrongPassword123!"
                }
                """;

        mockMvc.perform(post("/api/v1/identities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    void shouldReturn400WhenPasswordIsTooShort() throws Exception {

        String request = """
                {
                    "email": "shortpassword@example.com",
                    "password": "short"
                }
                """;

        mockMvc.perform(post("/api/v1/identities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }
}