package com.example.ecommercecore.service.impl;

import com.example.ecommercecore.entity.User;
import com.example.ecommercecore.entity.UserRole;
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
    private String secretKeyBase64; // Phải là Base64 của key >= 256-bit cho HS256

    @Value("${application.security.jwt.access-token.expiration}")
    private long accessTokenExpirationMillis; // ví dụ: 3600000 (1h)

    @Value("${application.security.jwt.refresh-token.expiration}")
    private long refreshTokenExpirationMillis; // ví dụ: 1209600000 (14d)

    @Value("${application.security.jwt.issuer:example-ecommerce}")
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
        return extractClaim(token, Claims::getSubject); // sub
    }

    @Override
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    @Override
    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = parseAllClaims(token);
        return resolver.apply(claims);
    }

    private Claims parseAllClaims(String token) {
        // JJWT 0.12.x style parsing + verifyWith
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
        return generateAccessToken(userDetails, defaultClaims(userDetails));
    }

    @Override
    public String generateAccessToken(UserDetails userDetails, Map<String, Object> extraClaims) {
        Instant now = Instant.now();
        Instant exp = now.plusMillis(accessTokenExpirationMillis);

        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())          // sub
                .issuer(issuer)
                .issuedAt(Date.from(now))                    // iat
                .expiration(Date.from(exp))                  // exp
                .signWith(signingKey, Jwts.SIG.HS256)        // chỉ định thuật toán
                .compact();
    }

    @Override
    public String generateRefreshToken(UserDetails userDetails) {
        Instant now = Instant.now();
        Instant exp = now.plusMillis(refreshTokenExpirationMillis);

        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");

        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(signingKey, Jwts.SIG.HS256)        // chỉ định thuật toán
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

    /**
     * Tạo claims mặc định: roles từ GrantedAuthority hoặc từ entity User (nếu có).
     */
    private Map<String, Object> defaultClaims(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();

        // 1) Lấy roles từ authorities (chuẩn nhất)
        LinkedHashSet<String> rolesFromAuthorities = Optional.ofNullable(userDetails.getAuthorities())
                .orElseGet(Collections::emptyList)
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        claims.put("roles", rolesFromAuthorities);

        // 2) (Tuỳ chọn) Nếu userDetails thực chất là entity User và bạn muốn merge thêm roles DB:
        if (userDetails instanceof User domainUser) {
            try {
                Set<String> roleNames = Optional.of(domainUser.getClass().getMethod("getUserRoles"))
                        .map(m -> {
                            try {
                                @SuppressWarnings("unchecked")
                                Set<UserRole> urs = (Set<UserRole>) m.invoke(domainUser);
                                if (urs == null) return Collections.<String>emptySet();
                                return urs.stream()
                                        .map(ur -> ur.getRole().getName())
                                        .collect(Collectors.toCollection(LinkedHashSet::new));
                            } catch (Exception e) {
                                return Collections.<String>emptySet();
                            }
                        })
                        .orElse(Collections.emptySet());

                if (!roleNames.isEmpty()) {
                    LinkedHashSet<String> merged = new LinkedHashSet<>(rolesFromAuthorities);
                    merged.addAll(roleNames);
                    claims.put("roles", merged);
                }
            } catch (NoSuchMethodException ignored) {
                // Không có getter userRoles thì bỏ qua
            }
        }

        return claims;
    }
}
