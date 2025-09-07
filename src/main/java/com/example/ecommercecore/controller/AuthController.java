package com.example.ecommercecore.controller;

import com.example.ecommercecore.dto.LoginRequest;
import com.example.ecommercecore.dto.request.RegisterRequest;
import com.example.ecommercecore.dto.response.AuthResponse;
import com.example.ecommercecore.dto.response.UserInfoResponse;
import com.example.ecommercecore.entity.User;
import com.example.ecommercecore.service.AuthService;
import com.example.ecommercecore.service.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Collections;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    // Configurable via application.yml/properties
    @Value("${application.security.jwt.refresh-token.cookie-name}")
    private String refreshTokenCookieName;

    @Value("${application.security.jwt.refresh-token.expiration-days}")
    private long refreshTokenExpirationDays;

    @Value("${application.security.jwt.cookie-secure:true}")
    private boolean cookieSecure;

    @Value("${application.security.jwt.cookie-samesite:Strict}")
    private String cookieSameSite; // Strict/Lax/None

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    /**
     * Đăng ký người dùng mới.
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("Đăng ký thành công!");
    }

    /**
     * Đăng nhập: trả Access Token ở body, Refresh Token via HttpOnly cookie.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        // 1) Xác thực
        User authenticatedUser = authService.authenticate(request);

        // 2) Chuẩn hóa thành UserDetails để phát JWT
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

        // 4) Set HttpOnly cookie cho refresh token
        ResponseCookie refreshTokenCookie = ResponseCookie.from(refreshTokenCookieName, refreshToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(Duration.ofDays(refreshTokenExpirationDays))
                .sameSite(cookieSameSite) // "Strict" | "Lax" | "None"
                .build();

        // 5) Body trả về
        AuthResponse responseBody = new AuthResponse(accessToken, new UserInfoResponse(authenticatedUser));

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
                .body(responseBody);
    }

    /**
     * Làm mới Access Token từ Refresh Token trong cookie.
     * Không thể dùng placeholder trong @CookieValue => đọc từ HttpServletRequest.
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(HttpServletRequest request) {
        String refreshToken = extractCookie(request, refreshTokenCookieName)
                .orElse(null);

        AuthResponse response = authService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(response);
    }

    /**
     * Lấy thông tin user hiện tại (yêu cầu bảo vệ bởi Security).
     */
    @GetMapping("/me")
    public ResponseEntity<UserInfoResponse> getCurrentUser(@org.springframework.security.core.annotation.AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        UserInfoResponse userInfo = authService.getUserInfoByEmail(userDetails.getUsername());
        return ResponseEntity.ok(userInfo);
    }

    /**
     * Đăng xuất: xóa refresh token cookie.
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        ResponseCookie emptyCookie = ResponseCookie.from(refreshTokenCookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0) // expire now
                .sameSite(cookieSameSite)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, emptyCookie.toString())
                .body("Đăng xuất thành công!");
    }

    // ===================== Helpers =====================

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
