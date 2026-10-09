package com.INFINITY_TECH.INFINITY_TECH;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PasswordEncoderTest {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldUseArgon2id() {
        String hash = passwordEncoder.encode("TestPassword123!");

        System.out.println("Hash: " + hash);

        assertTrue(hash.startsWith("$argon2id$"));
    }
}
