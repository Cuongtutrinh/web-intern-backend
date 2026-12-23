package com.example.demo.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class OAuth2LoginCodeServiceTest {

    private final OAuth2LoginCodeService service = new OAuth2LoginCodeService();

    @Test
    void codeCanBeUsedOnlyOnce() {
        String code = service.issue("lan@example.com");

        assertThat(service.consume(code)).contains("lan@example.com");
        assertThat(service.consume(code)).isEmpty();
    }

    @Test
    void expiredCodeIsRejected() {
        String code = service.issue("lan@example.com",
                Instant.now().minus(OAuth2LoginCodeService.TTL).minusSeconds(1));

        assertThat(service.consume(code)).isEmpty();
    }

    @Test
    void unknownCodeIsRejected() {
        assertThat(service.consume("lan@example.com")).isEmpty();
    }
}
