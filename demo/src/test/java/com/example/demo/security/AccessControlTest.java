package com.example.demo.security;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Kiểm tra phân quyền qua HTTP với JWT thật và database H2. */
@SpringBootTest
@AutoConfigureMockMvc
class AccessControlTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    @BeforeEach
    void createCustomer() {
        if (users.findByUsername("lan").isEmpty()) {
            users.save(User.builder().username("lan").email("lan@example.com")
                    .password(encoder.encode("secret123")).roles(Set.of("USER")).build());
        }
    }

    @Test
    void productsAreReadableWithoutLogin() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isOk());
    }

    @ParameterizedTest
    @CsvSource({
            "GET,/api/users",
            "GET,/api/orders/admin/all",
            "PUT,/api/orders/admin/ORD1/status",
            "DELETE,/api/products/deleteProduct/1",
            "DELETE,/api/danhmucs/permanent/1",
            "GET,/api/danhmucs/trash"
    })
    void adminEndpointsRejectAnonymousAndCustomers(String method, String path) throws Exception {
        mvc.perform(request(HttpMethod.valueOf(method), path).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());

        mvc.perform(request(HttpMethod.valueOf(method), path)
                        .header("Authorization", "Bearer " + login("lan", "secret123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListUsersWithoutSeeingPasswordHashes() throws Exception {
        mvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + login("admin", "test-admin-password")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lan")))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void customerCanReadOwnProfile() throws Exception {
        mvc.perform(get("/api/users/myinfo")
                        .header("Authorization", "Bearer " + login("lan", "secret123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.username").value("lan"));
    }

    @Test
    void oauth2EndpointDoesNotIssueTokenForUsername() throws Exception {
        mvc.perform(get("/auth/oauth2/success").param("email", "admin"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/auth/oauth2/success").param("code", "admin"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sepayWebhookRequiresApiKey() throws Exception {
        mvc.perform(post("/webhooks/sepay").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/webhooks/sepay").header("Authorization", "Apikey test-webhook-key")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
    }

    private String login(String username, String password) throws Exception {
        String body = mvc.perform(post("/auth/token").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("username", username, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).path("result").path("token").asText();
    }
}
