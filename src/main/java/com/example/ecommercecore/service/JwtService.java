// src/main/java/com/example/ecommercecore/service/JwtService.java
package com.example.ecommercecore.service;

import io.jsonwebtoken.Claims;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Date;
import java.util.Map;
import java.util.function.Function;

public interface JwtService {

    /* ===== Extract ===== */
    String extractUsername(String token);
    Date extractExpiration(String token);
    <T> T extractClaim(String token, Function<Claims, T> resolver);

    /** Type của token: "access" hoặc "refresh". */
    String extractType(String token);

    /** JWT ID (jti) – duy nhất mỗi token, dùng cho allowlist/blacklist Redis. */
    String extractJti(String token);

    /** Thời gian còn lại (ms) đến khi token hết hạn (không âm). */
    long getRemainingTtl(String token);

    /* ===== Generate ===== */
    String generateAccessToken(UserDetails userDetails);
    String generateAccessToken(UserDetails userDetails, Map<String, Object> extraClaims);
    String generateRefreshToken(UserDetails userDetails);

    /* ===== Validate ===== */
    boolean isTokenValid(String token, UserDetails userDetails);
}
