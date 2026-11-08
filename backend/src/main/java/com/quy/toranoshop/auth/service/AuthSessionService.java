package com.quy.toranoshop.auth.service;

import com.quy.toranoshop.auth.entity.AuthSession;
import com.quy.toranoshop.auth.repository.AuthSessionRepository;
import com.quy.toranoshop.taikhoan.entity.TaiKhoan;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthSessionService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long SESSION_HOURS = 24;
    private final AuthSessionRepository authSessionRepository;

    @Transactional
    public String create(TaiKhoan account) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        LocalDateTime now = LocalDateTime.now();
        authSessionRepository.deleteByExpiresAtBefore(now);
        authSessionRepository.save(new AuthSession(hash(token), account, now.plusHours(SESSION_HOURS)));
        return token;
    }

    @Transactional(readOnly = true)
    public Optional<TaiKhoan> findAccount(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        return authSessionRepository.findByTokenHashAndExpiresAtAfter(hash(token), LocalDateTime.now())
                .map(AuthSession::getTaiKhoan);
    }

    @Transactional
    public void revoke(String token) {
        if (token != null && !token.isBlank()) authSessionRepository.deleteByTokenHash(hash(token));
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
