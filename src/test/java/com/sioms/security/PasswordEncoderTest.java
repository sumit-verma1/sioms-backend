package com.sioms.security;

import com.sioms.security.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;



public class PasswordEncoderTest {

    private final PasswordEncoder passwordEncoder =
            new SecurityConfig().passwordEncoder();

    @Test
    void shouldEncodePassword() {
        String rawPassword = "DemoPassword@123";

        String encodedPassword = passwordEncoder.encode(rawPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(passwordEncoder.matches(
                rawPassword, encodedPassword));

    }
    @Test
    void shouldRejectIncorrectPassword() {

        String encodedPassword =
                passwordEncoder.encode("DemoPassword@123");

        assertFalse(passwordEncoder.matches(
                "WrongPassword", encodedPassword));
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {

        String password = "DemoPassword@123";

        String firstHash = passwordEncoder.encode(password);
        String secondHash = passwordEncoder.encode(password);

        assertNotEquals(firstHash, secondHash);

        assertTrue(passwordEncoder.matches(password, firstHash));
        assertTrue(passwordEncoder.matches(password, secondHash));
    }

}
