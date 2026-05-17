package com.github.miguelbarroso05.authProject.repository;

import com.github.miguelbarroso05.authProject.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {

    Optional<RefreshToken> findByToken(String refreshToken);

    List<RefreshToken> findByEmail(String email);
}
