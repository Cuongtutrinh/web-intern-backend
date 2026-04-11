package com.example.demo.scheduler;

import com.example.demo.service.ForgotPasswordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TokenCleanupScheduler {

    private final ForgotPasswordService forgotPasswordService;

    // Run every hour
    @Scheduled(cron = "0 0 * * * *")
    public void cleanupExpiredTokens() {
        log.info("Starting cleanup of expired password reset tokens");
        forgotPasswordService.cleanupExpiredTokens();
    }
}