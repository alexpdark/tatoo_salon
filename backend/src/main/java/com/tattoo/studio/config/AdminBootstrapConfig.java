package com.tattoo.studio.config;

import com.tattoo.studio.entity.Role;
import com.tattoo.studio.entity.User;
import com.tattoo.studio.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("!test")
public class AdminBootstrapConfig {

    @Bean
    ApplicationRunner adminBootstrap(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password) {
        return args -> {
            if (email.isBlank() || password.isBlank()) {
                return;
            }
            String normalizedEmail = email.trim().toLowerCase();
            if (users.existsByEmail(normalizedEmail)) {
                return;
            }
            if (password.length() < 8) {
                throw new IllegalStateException("ADMIN_PASSWORD must contain at least 8 characters");
            }
            User admin = new User();
            admin.setEmail(normalizedEmail);
            admin.setFirstName("Studio");
            admin.setLastName("Administrator");
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            users.save(admin);
        };
    }
}
