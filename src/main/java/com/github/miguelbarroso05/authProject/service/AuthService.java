package com.github.miguelbarroso05.authProject.service;

import com.github.miguelbarroso05.authProject.dto.LoginDto;
import com.github.miguelbarroso05.authProject.dto.RefreshTokenDto;
import com.github.miguelbarroso05.authProject.dto.TokenDto;
import com.github.miguelbarroso05.authProject.entity.RefreshToken;
import com.github.miguelbarroso05.authProject.exception.InvalidJwtToken;
import com.github.miguelbarroso05.authProject.exception.RefreshTokenNotFound;
import com.github.miguelbarroso05.authProject.repository.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;


    public TokenDto login(LoginDto loginDto) {

        Authentication authentication = authenticate(loginDto);
        if (!authentication.isAuthenticated()) {
            throw new BadCredentialsException("Wrong Credentials.");
        }
        String refreshToken = jwtService.createRefreshToken(loginDto.email());
        saveRefreshToken(loginDto.email(), refreshToken);
        return new TokenDto(
                jwtService.createLoginToken(loginDto.email()),
                refreshToken
        );
    }

    private Authentication authenticate(LoginDto loginDto) {
        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDto.email(),
                        loginDto.password()
                ));
    }

    public TokenDto refresh(RefreshTokenDto refreshTokenDto) {
        String rawToken = refreshTokenDto.refreshToken();
        if (rawToken == null || rawToken.trim()
                .isBlank()) {
            throw new IllegalArgumentException(
                    "Refresh Token can not be null."
            );
        }
        RefreshToken existingToken = refreshTokenRepository.findByToken(rawToken).orElseThrow(
                () -> new RefreshTokenNotFound("Invalid token.")
        );
        try {
            if (!existingToken.isValid()) {
                throw new InvalidJwtToken("Invalid token.");
            }
            Jws<Claims> parsedToken = jwtService.validateToken(rawToken);

            String email = parsedToken.getPayload()
                    .getSubject();

            String newRefreshToken = jwtService.createRefreshToken(email);
            saveRefreshToken(existingToken.getEmail(), newRefreshToken);
            setIsValidAndSave(
                    existingToken,
                    false
            );
            return new TokenDto(
                    jwtService.createLoginToken(email),
                    newRefreshToken
            );
        } catch (JwtException ex) {
            throw new InvalidJwtToken("Invalid token.");
        }
    }



    private void saveRefreshToken(String email, String token) {
        Jws<Claims> claimsJws = jwtService.validateToken(token);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(token);
        refreshToken.setExpiration(parseJwtDate(claimsJws));
        refreshToken.setEmail(email);
        setIsValidAndSave(
                refreshToken,
                true
        );
    }

    private static LocalDateTime parseJwtDate(Jws<Claims> parsedToken) {
        return LocalDateTime.ofInstant(
                parsedToken.getPayload()
                        .getExpiration()
                        .toInstant(),
                ZoneId.systemDefault()
        );
    }

    private void setIsValidAndSave(RefreshToken existingToken, boolean isValid) {
        existingToken.setValid(isValid);
        refreshTokenRepository.save(existingToken);
    }
}
