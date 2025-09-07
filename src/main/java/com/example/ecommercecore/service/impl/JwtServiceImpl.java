// src/main/java/com/example/ecommercecore/service/impl/JwtServiceImpl.java
package com.example.ecommercecore.service.impl;

import com.example.ecommercecore.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class JwtServiceImpl implements JwtService {

    @Value("${application.security.jwt.secret-key}")
    private String secretKeyBase64; // Base64 key (>=256-bit for HS256)

    @Value("${application.security.jwt.access-token.expiration}")
    private long accessTokenExpirationMillis;

    @Value("${application.security.jwt.refresh-token.expiration}")
    private long refreshTokenExpirationMillis;

    @Value("${application.security.jwt.issuer:ecommerce-core}")
    private String issuer;

    private SecretKey signingKey;

    @PostConstruct
    void initKey() {
        if (secretKeyBase64 == null || secretKeyBase64.isBlank()) {
            throw new IllegalStateException("JWT secret-key (Base64) chưa được cấu hình!");
        }
        byte[] keyBytes = Decoders.BASE64.decode(secretKeyBase64);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    // ===================== Extract =====================

    @Override
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    @Override
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    @Override
    public String extractType(String token) {
        return extractClaim(token, c -> c.get("type", String.class));
    }

    @Override
    public String extractJti(String token) {
        return extractClaim(token, c -> c.get("jti", String.class));
    }

    @Override
    public long getRemainingTtl(String token) {
        Date exp = extractExpiration(token);
        long ms = exp.getTime() - System.currentTimeMillis();
        return Math.max(ms, 0L);
    }

    @Override
    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = parseAllClaims(token);
        return resolver.apply(claims);
    }

    private Claims parseAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private boolean isTokenExpired(String token) {
        Date exp = extractExpiration(token);
        return exp.before(new Date());
    }

    // ===================== Generate =====================

    @Override
    public String generateAccessToken(UserDetails userDetails) {
        Map<String, Object> claims = defaultClaims(userDetails);
        // ép type + jti cho access token
        claims.put("type", "access");
        claims.put("jti", UUID.randomUUID().toString());
        return buildToken(userDetails.getUsername(), claims, accessTokenExpirationMillis);
    }

    @Override
    public String generateAccessToken(UserDetails userDetails, Map<String, Object> extraClaims) {
        Map<String, Object> claims = new HashMap<>(defaultClaims(userDetails));
        if (extraClaims != null) claims.putAll(extraClaims);
        claims.put("type", "access");
        claims.put("jti", UUID.randomUUID().toString());
        return buildToken(userDetails.getUsername(), claims, accessTokenExpirationMillis);
    }

    @Override
    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");
        claims.put("jti", UUID.randomUUID().toString());
        return buildToken(userDetails.getUsername(), claims, refreshTokenExpirationMillis);
    }

    private String buildToken(String subject, Map<String, Object> claims, long ttlMs) {
        Instant now = Instant.now();
        Instant exp = now.plusMillis(ttlMs);
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    // ===================== Validate =====================

    @Override
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username != null
                && username.equalsIgnoreCase(userDetails.getUsername())
                && !isTokenExpired(token);
    }

    // ===================== Helpers =====================

    private Map<String, Object> defaultClaims(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        // nhúng roles từ GrantedAuthority vào token để client tiện hiển thị
        LinkedHashSet<String> roles = Optional.ofNullable(userDetails.getAuthorities())
                .orElseGet(Collections::emptyList)
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        claims.put("roles", roles);
        return claims;
    }
}
