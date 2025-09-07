// src/main/java/com/example/ecommercecore/service/impl/AuthServiceImpl.java
package com.example.ecommercecore.service.impl;

import com.example.ecommercecore.dto.auth.request.LoginRequest;
import com.example.ecommercecore.dto.auth.request.RegisterRequest;
import com.example.ecommercecore.dto.auth.response.AuthResponse;
import com.example.ecommercecore.dto.auth.response.UserInfoResponse;
import com.example.ecommercecore.entity.User;
import com.example.ecommercecore.repository.UserRepository;
import com.example.ecommercecore.service.AuthService;
import com.example.ecommercecore.service.JwtService;
import com.example.ecommercecore.util.RedisKeys;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StringRedisTemplate redis;

    // cấu hình từ application.properties
    private final long refreshExpMs;
    private final long accessExpMs;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           StringRedisTemplate redis) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.redis = redis;
        this.refreshExpMs = Long.parseLong(System.getProperty(
                "application.security.jwt.refresh-token.expiration", "1209600000"));
        this.accessExpMs = Long.parseLong(System.getProperty(
                "application.security.jwt.access-token.expiration", "3600000"));
    }

    /* ============ REGISTER ============ */

    @Override
    public User register(RegisterRequest request) {
        userRepository.findByEmail(request.getEmail()).ifPresent(u -> {
            throw new IllegalStateException("Email đã được sử dụng");
        });

        User newUser = new User();
        newUser.setEmail(request.getEmail().trim());
        newUser.setFullName(request.getFullName());
        newUser.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        newUser.setStatus("ACTIVE");
        newUser.setIsSeller(Boolean.FALSE);
        newUser.setEmailVerified(Boolean.FALSE);
        newUser.setPhoneVerified(Boolean.FALSE);
        newUser.setCreatedAt(OffsetDateTime.now());
        newUser.setUpdatedAt(OffsetDateTime.now());
        return userRepository.save(newUser);
    }

    /* ============ LOGIN (có rate-limit) ============ */

    @Override
    public User authenticate(LoginRequest request) {
        // rate-limit: 5 lần/15 phút theo email
        String emailKey = RedisKeys.loginFailEmail(request.getEmail());
        long fail = incrWithTtl(emailKey, Duration.ofMinutes(15));
        if (fail > 5) throw new IllegalStateException("Quá nhiều lần đăng nhập thất bại. Vui lòng thử lại sau.");

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Email hoặc mật khẩu không đúng"));

        String status = Optional.ofNullable(user.getStatus()).orElse("ACTIVE").toUpperCase(Locale.ROOT);
        if ("BLOCKED".equals(status) || "DELETED".equals(status)) {
            throw new IllegalStateException("Tài khoản không khả dụng");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            // ghi nhận fail (đã incr ở trên)
            throw new IllegalArgumentException("Email hoặc mật khẩu không đúng");
        }

        // login thành công -> reset đếm fail
        redis.delete(emailKey);

        user.setLastLoginAt(OffsetDateTime.now());
        user.setUpdatedAt(OffsetDateTime.now());
        userRepository.save(user);

        return user;
    }

    private long incrWithTtl(String key, Duration ttl) {
        Long v = redis.opsForValue().increment(key);
        if (v != null && v == 1L) {
            redis.expire(key, ttl);
        }
        return v == null ? 0 : v;
    }

    /* ============ REFRESH TOKEN (allowlist) ============ */

    @Override
    public AuthResponse refreshAccessToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("Thiếu refresh token");
        }

        String email = jwtService.extractUsername(refreshToken);
        String type = jwtService.extractType(refreshToken);
        String jti = jwtService.extractJti(refreshToken);
        if (!"refresh".equalsIgnoreCase(type)) {
            throw new IllegalArgumentException("Refresh token không hợp lệ");
        }
        // kiểm tra allowlist trong Redis
        String allowKey = RedisKeys.rtAllow(jti);
        Boolean exists = redis.hasKey(allowKey);
        if (exists == null || !exists) {
            throw new IllegalArgumentException("Refresh token đã bị thu hồi hoặc không hợp lệ");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản không tồn tại"));

        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash() == null ? "" : user.getPasswordHash())
                .authorities(Collections.emptyList())
                .accountLocked(false)
                .disabled(false)
                .build();

        if (!jwtService.isTokenValid(refreshToken, principal)) {
            throw new IllegalArgumentException("Refresh token hết hạn hoặc không hợp lệ");
        }

        String newAccessToken = jwtService.generateAccessToken(principal);
        return new AuthResponse(newAccessToken, refreshToken);
    }

    /* ============ Khi phát hành token (ví dụ trong Controller) ============ */
    // GỢI Ý: Sau khi generate refresh token, hãy lấy jti & put vào allowlist với TTL = refreshExpMs:
    public void allowlistRefresh(String refreshToken) {
        String jti = jwtService.extractJti(refreshToken);
        redis.opsForValue().set(RedisKeys.rtAllow(jti), "1", refreshExpMs, TimeUnit.MILLISECONDS);
    }

    public void revokeRefresh(String refreshToken) {
        String jti = jwtService.extractJti(refreshToken);
        redis.delete(RedisKeys.rtAllow(jti));
    }

    /* ============ USER INFO CACHE ============ */

    @Override
    @Cacheable(value = "user:info", key = "#email")
    public UserInfoResponse getUserInfoByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
        return new UserInfoResponse(user);
    }

    // Khi cập nhật hồ sơ ở service khác, nhớ evict:
    @CacheEvict(value = "user:info", key = "#email")
    public void evictUserInfoCache(String email) {
        // no-op
    }
}
