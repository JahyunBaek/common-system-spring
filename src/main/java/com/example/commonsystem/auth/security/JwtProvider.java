package com.example.commonsystem.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

public class JwtProvider {

    private final JwtProperties props;
    private final SecretKey key;

    public JwtProvider(JwtProperties props) {
        this.props = props;
        byte[] raw = props.secret().getBytes(StandardCharsets.UTF_8);
        if (raw.length < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 bytes for HS256");
        }
        this.key = Keys.hmacShaKeyFor(raw);
    }

    public String createAccessToken(AuthUser user) {
        Instant now = Instant.now();
        Date issuedAt = Date.from(now);
        Date exp = Date.from(now.plus(props.accessMinutes(), ChronoUnit.MINUTES));

        Claims claims = Jwts.claims()
                .subject(String.valueOf(user.userId()))
                .issuer(props.issuer())
                .add("username", user.username())
                .add("role", user.roleCode())
                .add("displayName", user.displayName())
                .build();

        return Jwts.builder()
                .claims(claims)
                .issuedAt(issuedAt)
                .expiration(exp)
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public JwtParsed parseAndValidate(String token) {
        Claims payload = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String iss = payload.getIssuer();
        if (iss == null || !iss.equals(props.issuer())) {
            throw new IllegalArgumentException("Invalid issuer");
        }

        long userId = Long.parseLong(payload.getSubject());
        String username = payload.get("username", String.class);
        String role = payload.get("role", String.class);
        String displayName = payload.get("displayName", String.class);

        Date exp = payload.getExpiration();
        return new JwtParsed(userId, username, role, displayName, exp.toInstant());
    }

    public record JwtParsed(
            long userId,
            String username,
            String roleCode,
            String displayName,
            Instant expiresAt
    ) {}
}
