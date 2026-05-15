package com.github.miguelbarroso05.authProject.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.key}")
    private String key;

    public String createToken(String email) {
        Date expiration = getExpiration();
        Key jwtKey = getJwtKey();
        return Jwts
                .builder()
                .subject(email)
                .expiration(expiration)
                .signWith(jwtKey)
                .compact();
    }

    public Jws<Claims> validateToken(String jwtToken) {
        JwtParser jwtParser = Jwts
                .parser()
                .verifyWith(getJwtKey())
                .build();
        return jwtParser.parseSignedClaims(jwtToken);
    }

    private static Date getExpiration() {
        return Date.from(LocalDateTime
                .now()
                .plusMinutes(10)
                .toInstant(ZoneOffset.UTC));
    }

    private SecretKey getJwtKey() {
        return Keys.hmacShaKeyFor(key.getBytes());
    }

}
