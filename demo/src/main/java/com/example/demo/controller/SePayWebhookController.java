package com.example.demo.controller;

import com.example.demo.service.SePayWebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/webhooks/sepay")
@RequiredArgsConstructor
@Slf4j
public class SePayWebhookController {

    private final SePayWebhookService webhookService;

    @Value("${sepay.webhook-key:}")
    private String webhookKey;

    @PostMapping
    public ResponseEntity<String> handleWebhook(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody String payload) {
        if (!isAuthorized(authorization)) {
            log.warn("Rejected SePay webhook with invalid API key");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }
        log.info("Received SePay webhook");
        webhookService.handleWebhook(payload);
        return ResponseEntity.ok("OK");
    }

    // SePay gửi header: Authorization: Apikey <key>
    private boolean isAuthorized(String authorization) {
        if (webhookKey.isBlank() || authorization == null) {
            return false;
        }
        return MessageDigest.isEqual(
                ("Apikey " + webhookKey).getBytes(StandardCharsets.UTF_8),
                authorization.getBytes(StandardCharsets.UTF_8));
    }
}