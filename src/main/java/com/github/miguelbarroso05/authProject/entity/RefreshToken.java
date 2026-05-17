package com.github.miguelbarroso05.authProject.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class RefreshToken {

    @Id
    private String token;
    private String email;
    private LocalDateTime expiration;
    private boolean isValid;
}
