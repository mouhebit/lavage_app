package com.lavage.app;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGeneratorTest {
    @Test
    public void generatePassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = "$2a$10$KjDLAb5Im8b6.UZDWwsXo.4hUQw6dhsFO9NTTMcrMNgI6djB6QJ3.";
        String[] candidates = {
            "password", "admin", "superadmin", "client", "client123",
            "admin123", "superadmin123", "123456", "lavage123", "lavage",
            "admin_lavage", "admin@lavage.com", "superadmin@lavage.com"
        };
        for (String c : candidates) {
            if (encoder.matches(c, hash)) {
                System.out.println("FOUND_MATCH: " + c);
            }
        }
    }
}
