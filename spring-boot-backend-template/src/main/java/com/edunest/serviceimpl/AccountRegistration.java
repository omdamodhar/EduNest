package com.edunest.serviceimpl;

import com.edunest.entity.LoginDetails;
import com.edunest.entity.UserRole;
import com.edunest.repository.LoginDetailsRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
class AccountRegistration {
    private final LoginDetailsRepository accounts;
    private final PasswordEncoder encoder;

    AccountRegistration(LoginDetailsRepository accounts, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    LoginDetails prepare(String name, String email, String password, UserRole role) {
        String normalizedEmail = normalize(email);
        if (accounts.existsByEmail(normalizedEmail)) {
            throw duplicateEmail();
        }
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Use at least 8 characters and at most 72 UTF-8 bytes for the password.");
        }
        return LoginDetails.builder().name(name.strip()).email(normalizedEmail)
            .password(encoder.encode(password)).role(role).build();
    }

    LoginDetails save(LoginDetails user) {
        try {
            return accounts.saveAndFlush(user);
        } catch (DataIntegrityViolationException error) {
            if (error.getMostSpecificCause() instanceof java.sql.SQLException sql
                && sql.getErrorCode() == 1062) {
                throw duplicateEmail();
            }
            throw error;
        }
    }

    static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static ResponseStatusException duplicateEmail() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "An account already uses this email.");
    }
}
