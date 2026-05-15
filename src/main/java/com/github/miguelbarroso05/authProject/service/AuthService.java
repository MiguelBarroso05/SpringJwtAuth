package com.github.miguelbarroso05.authProject.service;

import com.github.miguelbarroso05.authProject.dto.LoginDto;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public String login(LoginDto loginDto) {

        Authentication authentication = authenticate(loginDto);
        if (!authentication.isAuthenticated()) {
            throw new RuntimeException();
        }
        return jwtService.createToken(authentication.getName())   ;
    }

    private Authentication authenticate(LoginDto loginDto) {
        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.email(), loginDto.password()));
    }
}
