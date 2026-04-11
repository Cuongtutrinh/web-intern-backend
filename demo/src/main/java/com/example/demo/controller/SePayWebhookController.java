package com.example.demo.controller;

import com.example.demo.service.SePayWebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhooks/sepay")
@RequiredArgsConstructor
@Slf4j
public class SePayWebhookController {

    private final SePayWebhookService webhookService;

    @PostMapping
    public ResponseEntity<String> handleWebhook(@RequestBody String payload) {
        log.info("Received SePay webhook");
        webhookService.handleWebhook(payload);
        return ResponseEntity.ok("OK");
    }
}