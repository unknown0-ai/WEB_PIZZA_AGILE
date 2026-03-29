package com.pizzashop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Tách PasswordEncoder ra class riêng để tránh circular dependency:
 *
 *   SecurityConfig  →  UserService  →  PasswordEncoder  →  SecurityConfig  ❌
 *
 * Sau khi tách:
 *   PasswordEncoderConfig  (không phụ thuộc gì)
 *        ↓
 *   UserService  →  PasswordEncoder ✓
 *        ↓
 *   SecurityConfig  →  UserService ✓
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}