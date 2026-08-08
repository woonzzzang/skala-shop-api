package com.sk.skala.pointshop.tools;

import com.sk.skala.pointshop.exception.ErrorCode;
import com.sk.skala.pointshop.exception.ResponseException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Duration;
import java.util.Arrays;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private final Key key;
    private final long expirationMs;
    private final String cookieName;

    public JwtUtil(
        @Value("${jwt.secret}") String secret,
        @Value("${jwt.expiration-ms}") long expirationMs,
        @Value("${jwt.cookie-name}") String cookieName
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
        this.cookieName = cookieName;
    }

    public String createToken(String customerId) {
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
            .setSubject(customerId)
            .setIssuedAt(now)
            .setExpiration(expiresAt)
            .signWith(key)
            .compact();
    }

    public String extractCustomerId(HttpServletRequest request) {
        String token = extractToken(request);
        try {
            Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new ResponseException(ErrorCode.NOT_AUTHENTICATED, "Invalid authentication token");
        }
    }

    public ResponseCookie createAccessCookie(String token) {
        return ResponseCookie.from(cookieName, token)
            .httpOnly(true)
            .secure(false)
            .sameSite("Lax")
            .path("/")
            .maxAge(Duration.ofMillis(expirationMs))
            .build();
    }

    public ResponseCookie createExpiredCookie() {
        return ResponseCookie.from(cookieName, "")
            .httpOnly(true)
            .secure(false)
            .sameSite("Lax")
            .path("/")
            .maxAge(0)
            .build();
    }

    private String extractToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            throw new ResponseException(ErrorCode.NOT_AUTHENTICATED, "Authentication cookie is missing");
        }
        return Arrays.stream(cookies)
            .filter(cookie -> cookieName.equals(cookie.getName()))
            .map(Cookie::getValue)
            .findFirst()
            .orElseThrow(() -> new ResponseException(ErrorCode.NOT_AUTHENTICATED, "Authentication cookie is missing"));
    }
}
