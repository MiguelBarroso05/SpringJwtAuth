package com.github.miguelbarroso05.authProject.dto;

public record TokenDto(
        String loginToken,
        String refreshToken
) {
}
