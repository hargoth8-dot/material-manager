package com.club.material.catalog.security;

import com.club.material.catalog.user.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Instant;
import java.util.Date;

@Service
public class TokenService {

    private final Key key;
    private final long accessTokenValidity;
    private final long refreshTokenValidity;

    public TokenService(
            @Value("${JWT_SECRET:secretsecretsecretsecret}") String secret,
            @Value("${JWT_EXPIRATION:86400}") long accessTokenValidity,   // ⏰ 24h (par défaut)
            @Value("${JWT_REFRESH:2592000}") long refreshTokenValidity    // ⏰ 30 jours (par défaut)
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.accessTokenValidity = accessTokenValidity;
        this.refreshTokenValidity = refreshTokenValidity;
    }

    // ---------------------------
    // 🔹 Génération Access Token
    // ---------------------------
    public String generateAccessToken(User user) {
        return Jwts.builder()
                .setSubject(user.getId().toString())
                .claim("email", user.getEmail())
                // 👉 stocke les rôles bruts (USER, ADMIN)
                .claim("roles", user.getRoles().stream().map(Enum::name).toList())
                .setIssuedAt(new Date())
                .setExpiration(Date.from(Instant.now().plusSeconds(accessTokenValidity)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // ---------------------------
    // 🔹 Génération Refresh Token
    // ---------------------------
    public String generateRefreshToken(User user) {
        return Jwts.builder()
                .setSubject(user.getId().toString())
                .claim("type", "refresh")
                // 👉 idem, rôles bruts
                .claim("roles", user.getRoles().stream().map(Enum::name).toList())
                .setIssuedAt(new Date())
                .setExpiration(Date.from(Instant.now().plusSeconds(refreshTokenValidity)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // ---------------------------
    // 🔹 Parsing / Validation
    // ---------------------------
    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }
}
