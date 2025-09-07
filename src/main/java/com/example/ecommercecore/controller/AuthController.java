// src/main/java/com/example/ecommercecore/controller/AuthController.java
package com.example.ecommercecore.controller;

import com.example.ecommercecore.api.ApiResponse;
import com.example.ecommercecore.dto.auth.request.LoginRequest;
import com.example.ecommercecore.dto.auth.request.RegisterRequest;
import com.example.ecommercecore.dto.auth.response.AuthResponse;
import com.example.ecommercecore.dto.auth.response.UserInfoResponse;
import com.example.ecommercecore.entity.User;
import com.example.ecommercecore.helper.Helper;
import com.example.ecommercecore.service.AuthService;
import com.example.ecommercecore.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Collections;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Đăng ký/Đăng nhập, Refresh token, Lấy thông tin hiện tại, Đăng xuất")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final Helper helper;

    @Value("${application.security.jwt.refresh-token.cookie-name}")
    private String refreshTokenCookieName;

    @Value("${application.security.jwt.refresh-token.expiration-days}")
    private long refreshTokenExpirationDays;

    @Value("${application.security.jwt.cookie-secure:true}")
    private boolean cookieSecure;

    @Value("${application.security.jwt.cookie-samesite:Strict}")
    private String cookieSameSite; // Strict/Lax/None

    public AuthController(AuthService authService, JwtService jwtService, Helper helper) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.helper = helper;
    }

    // ========================= REGISTER =========================

    @Operation(summary = "Đăng ký tài khoản")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return helper.created("auth.register.success", null);
    }

    // ========================= LOGIN =========================

    @Operation(summary = "Đăng nhập, trả accessToken & refreshToken (cookie)")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        // 1) Xác thực domain User
        User authenticatedUser = authService.authenticate(request);

        // 2) Map sang UserDetails để ký JWT
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername(authenticatedUser.getEmail())
                .password(authenticatedUser.getPasswordHash() == null ? "" : authenticatedUser.getPasswordHash())
                .authorities(Collections.emptyList())
                .accountLocked(false)
                .disabled(false)
                .build();

        // 3) Tạo token
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);

        // 4) Ghi refresh token vào HttpOnly Cookie
        ResponseCookie refreshTokenCookie = ResponseCookie.from(refreshTokenCookieName, refreshToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(Duration.ofDays(refreshTokenExpirationDays))
                .sameSite(cookieSameSite)
                .build();

        AuthResponse payload = new AuthResponse(accessToken, refreshToken);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
                .body(ApiResponse.ok("auth.login.success",
                        "",
                        payload));
    }

    // ========================= REFRESH =========================

    @Operation(summary = "Làm mới access token từ refresh token (cookie)")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(HttpServletRequest request) {
        String refreshToken = extractCookie(request, refreshTokenCookieName).orElse(null);
        if (refreshToken == null || refreshToken.isBlank()) {
            // 401 với thông điệp i18n
            return helper.unauthorized();
        }
        AuthResponse resp = authService.refreshAccessToken(refreshToken);
        return helper.ok("auth.refresh.success", null, resp);
    }

    // ========================= CURRENT USER =========================

    @Operation(summary = "Lấy thông tin người dùng hiện tại (cần Bearer token)")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getCurrentUser(
            @org.springframework.security.core.annotation.AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return helper.unauthorized();
        }
        UserInfoResponse userInfo = authService.getUserInfoByEmail(userDetails.getUsername());
        return helper.ok("auth.me.success", null, userInfo);
    }

    // ========================= LOGOUT =========================

    @Operation(summary = "Đăng xuất (xóa refresh token cookie)")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        ResponseCookie emptyCookie = ResponseCookie.from(refreshTokenCookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0) // expire now
                .sameSite(cookieSameSite)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, emptyCookie.toString())
                .body(ApiResponse.ok("auth.logout.success", ""));
    }

    // ========================= Helpers =========================

    private Optional<String> extractCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return Optional.empty();
        for (Cookie c : request.getCookies()) {
            if (name.equals(c.getName())) {
                return Optional.ofNullable(c.getValue());
            }
        }
        return Optional.empty();
    }
}
