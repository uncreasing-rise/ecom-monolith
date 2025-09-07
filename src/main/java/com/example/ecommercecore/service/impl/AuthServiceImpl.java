package com.example.ecommercecore.service.impl;

import com.example.ecommercecore.dto.auth.request.LoginRequest;
import com.example.ecommercecore.dto.auth.request.RegisterRequest;
import com.example.ecommercecore.dto.auth.response.AuthResponse;
import com.example.ecommercecore.dto.auth.response.UserInfoResponse;
import com.example.ecommercecore.entity.User;
import com.example.ecommercecore.repository.UserRepository;
import com.example.ecommercecore.service.AuthService;
import com.example.ecommercecore.service.JwtService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }



    @Override
    public User register(RegisterRequest request) {
        // 1) Email unique
        userRepository.findByEmail(request.getEmail()).ifPresent(u -> {
            throw new IllegalStateException("Email đã được sử dụng");
        });

        // 2) Tạo user mới + set mặc định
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

    @Override
    public User authenticate(LoginRequest request) {
        // 1) Tìm user theo email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Email hoặc mật khẩu không đúng"));

        // 2) Kiểm tra status
        String status = Optional.ofNullable(user.getStatus()).orElse("ACTIVE").toUpperCase(Locale.ROOT);
        if ("BLOCKED".equals(status) || "DELETED".equals(status)) {
            throw new IllegalStateException("Tài khoản không khả dụng");
        }

        // 3) So khớp password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Email hoặc mật khẩu không đúng");
        }

        // 4) Cập nhật last_login_at
        user.setLastLoginAt(OffsetDateTime.now());
        user.setUpdatedAt(OffsetDateTime.now());
        userRepository.save(user);

        return user;
    }

    @Override
    public AuthResponse refreshAccessToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("Thiếu refresh token");
        }

        // 1) Lấy email (subject) từ token
        String email = jwtService.extractUsername(refreshToken);

        // 2) Validate "type" = "refresh"
        String type = jwtService.extractClaim(refreshToken, claims -> claims.get("type", String.class));
        if (!"refresh".equalsIgnoreCase(type)) {
            throw new IllegalArgumentException("Refresh token không hợp lệ");
        }

        // 3) Tìm user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản không tồn tại"));

        // 4) Xây principal để validate token và phát access token mới
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash() == null ? "" : user.getPasswordHash())
                .authorities(Collections.emptyList())
                .accountLocked(false)
                .disabled(false)
                .build();

        // 5) Check token hợp lệ với principal (hạn + subject)
        if (!jwtService.isTokenValid(refreshToken, principal)) {
            throw new IllegalArgumentException("Refresh token hết hạn hoặc không hợp lệ");
        }

        // 6) Phát access token mới
        String newAccessToken = jwtService.generateAccessToken(principal);

        // 7) Trả về AuthResponse (có thể trả luôn user info)
        return new AuthResponse(newAccessToken, refreshToken);
    }

    @Override
    public UserInfoResponse getUserInfoByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
        return new UserInfoResponse(user);
    }
}
