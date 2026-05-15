package com.github.miguelbarroso05.authProject;

import com.github.miguelbarroso05.authProject.entity.AppUser;
import com.github.miguelbarroso05.authProject.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@RequiredArgsConstructor
public class AuthProject implements CommandLineRunner {

    private final UserRepository userRepository;

    public static void main(String[] args) {
        SpringApplication.run(AuthProject.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        AppUser u = new AppUser();
        u.setEmail("miguel@mail.com");
        u.setPassword(encoder.encode("123"));
        userRepository.save(u);
    }
}
