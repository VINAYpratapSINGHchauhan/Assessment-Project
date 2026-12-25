package com.CampusFlow.CampusFlow.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.CampusFlow.CampusFlow.entity.User;
import com.CampusFlow.CampusFlow.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${admin.initial-password:}") String password) {

        return args -> {

            if (userRepository.countByRole("ADMIN") == 0) {

                if (password.isBlank()) {
                    throw new IllegalStateException(
                            "Initial admin password is required");
                }

                User admin = new User();

                admin.setName("Campus Admin");
                admin.setEmail("admin@campusflow.com");
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole("ADMIN");
                admin.setActive(true);

                userRepository.save(admin);
            }
        };
    }
}