package com.edunest.config;

import com.edunest.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class AdminBootstrap {
    @Bean
    ApplicationRunner initializeAdmin(AuthService auth,
                                      @Value("${edunest.admin.email:}") String email,
                                      @Value("${edunest.admin.password:}") String password) {
        return args -> {
            if (password.isBlank()) {
                return;
            }
            if (email.isBlank()) {
                throw new IllegalStateException("Set EDUNEST_ADMIN_EMAIL to create the admin account.");
            }
            auth.initializeAdmin(email, password);
        };
    }
}
