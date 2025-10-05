package com.club.material.catalog.config;

import com.club.material.catalog.user.Role;
import com.club.material.catalog.user.User;
import com.club.material.catalog.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            // --- ADMIN ---
            if (userRepository.findByEmailIgnoreCase("admin@example.com").isEmpty()) {
                User admin = User.builder()
                        .email("admin@example.com")
                        .passwordHash(passwordEncoder.encode("Admin!2025_LocalTest"))
                        .active(true)
                        .roles(Set.of(Role.ADMIN, Role.USER)) // admin a aussi le rôle USER
                        .build();

                userRepository.save(admin);
                System.out.println("✅ Admin créé : admin@example.com / Admin!2025_LocalTest");
            }

            // --- USER ---
            if (userRepository.findByEmailIgnoreCase("user1@example.com").isEmpty()) {
                User user = User.builder()
                        .email("user1@example.com")
                        .passwordHash(passwordEncoder.encode("User!2025_LocalTest"))
                        .active(true)
                        .roles(Set.of(Role.USER))
                        .build();

                userRepository.save(user);
                System.out.println("✅ User créé : user1@example.com / User!2025_LocalTest");
            }
        };
    }
}
