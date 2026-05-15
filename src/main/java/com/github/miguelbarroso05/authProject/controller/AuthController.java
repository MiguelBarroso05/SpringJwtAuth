package com.github.miguelbarroso05.authProject.controller;

import com.github.miguelbarroso05.authProject.dto.LoginDto;
import com.github.miguelbarroso05.authProject.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginDto loginDto) {
        log.info("Entrou!!");
        return ResponseEntity.ok(authService.login(loginDto));
    }
}
