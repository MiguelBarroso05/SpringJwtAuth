package com.github.miguelbarroso05.authProject.service;

import com.github.miguelbarroso05.authProject.entity.RefreshToken;
import com.github.miguelbarroso05.authProject.repository.RefreshTokenRepository;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtService {

    @Value("${jwt.key}")
    private String key;

    public String createRefreshToken(String email) {
        return createToken(
                email,
                getRefreshExpiration(),
                getJwtKey()
        );
    }

    public String createLoginToken(String email) {
        return createToken(
                email,
                getLoginExpiration(),
                getJwtKey()
        );
    }

    private static String createToken(String email, Date expiration, Key jwtKey) {
        return Jwts
                .builder()
                .subject(email)
                .expiration(expiration)
                .signWith(jwtKey)
                .compact();
    }

    public Jws<Claims> validateToken(String jwtToken) throws JwtException {
        JwtParser jwtParser = Jwts
                .parser()
                .verifyWith(getJwtKey())
                .build();
        return jwtParser.parseSignedClaims(jwtToken);
    }

    private static Date getLoginExpiration() {
        return Date.from(LocalDateTime
                .now()
                .plusMinutes(10)
                .toInstant(ZoneOffset.UTC));
    }

    private static Date getRefreshExpiration() {
        return Date.from(LocalDateTime
                .now()
                .plusDays(1)
                .toInstant(ZoneOffset.UTC));
    }


    private SecretKey getJwtKey() {
        return Keys.hmacShaKeyFor(key.getBytes());
    }

}
