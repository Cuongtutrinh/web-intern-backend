package com.example.demo.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cấp mã dùng một lần sau khi đăng nhập OAuth2 thành công.
 * Frontend đổi mã này lấy JWT, nên không ai lấy được token chỉ bằng email.
 */
@Service
public class OAuth2LoginCodeService {

    static final Duration TTL = Duration.ofMinutes(1);

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Entry> codes = new ConcurrentHashMap<>();

    public String issue(String username) {
        return issue(username, Instant.now());
    }

    String issue(String username, Instant now) {
        codes.values().removeIf(entry -> entry.expiresAt().isBefore(now));

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        codes.put(code, new Entry(username, now.plus(TTL)));
        return code;
    }

    public Optional<String> consume(String code) {
        return Optional.ofNullable(codes.remove(code))
                .filter(entry -> entry.expiresAt().isAfter(Instant.now()))
                .map(Entry::username);
    }

    private record Entry(String username, Instant expiresAt) {
    }
}
