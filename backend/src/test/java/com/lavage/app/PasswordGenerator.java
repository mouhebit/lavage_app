package com.lavage.app;

public class PasswordGenerator {
    public static void main(String[] args) {
        org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        System.out.println("GEN_PASS: " + encoder.encode("password"));
    }
}
