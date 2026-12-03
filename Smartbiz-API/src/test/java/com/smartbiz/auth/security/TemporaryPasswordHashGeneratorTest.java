package com.smartbiz.auth.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class TemporaryPasswordHashGeneratorTest {

    @Test
    void generatePasswordHash() {
        String newPassword = "SnehaSahu@1485";

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        System.out.println(
                "GENERATED_BCRYPT_HASH=" + encoder.encode(newPassword)
        );
    }
}