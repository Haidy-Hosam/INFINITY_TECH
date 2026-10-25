package com.INFINITY_TECH.INFINITY_TECH.seeder;

import com.INFINITY_TECH.INFINITY_TECH.config.AdminProperties;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.Role;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties adminProperties;

    @Override
    @Transactional
    public void run(String... args) {

        for (AdminProperties.AdminAccount account
                : adminProperties.getAdmins()) {

            String email = account.getEmail();
            String password = account.getPassword();
            String username = account.getUsername();

            if (username == null || username.isBlank()
                    || email == null || email.isBlank()
                    || password == null || password.isBlank()) {
                continue;
            }

            username = username.trim();
            email = email.trim().toLowerCase(Locale.ROOT);

            if (userRepo.existsByDisplayUsername(username)) {
                continue;
            }

            if (userRepo.existsByEmail(email)) {
                continue;
            }

            User admin = new User();
            admin.setEmail(email);
            admin.setDisplayUsername(username);
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setRole(Role.ADMIN);
            admin.setActive(true);

            userRepo.save(admin);
        }
    }
}