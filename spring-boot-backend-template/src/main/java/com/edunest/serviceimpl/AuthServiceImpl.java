package com.edunest.serviceimpl;

import com.edunest.dto.AccountResponse;
import com.edunest.dto.LoginRequest;
import com.edunest.entity.LoginDetails;
import com.edunest.entity.TeacherApprovalStatus;
import com.edunest.entity.UserRole;
import com.edunest.repository.LoginDetailsRepository;
import com.edunest.repository.TeacherProfileRepository;
import com.edunest.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {
    private final LoginDetailsRepository accounts;
    private final TeacherProfileRepository teachers;
    private final AccountRegistration registration;
    private final PasswordEncoder encoder;
    private final String dummyHash;

    AuthServiceImpl(LoginDetailsRepository accounts, TeacherProfileRepository teachers,
                    AccountRegistration registration, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.teachers = teachers;
        this.registration = registration;
        this.encoder = encoder;
        this.dummyHash = encoder.encode(UUID.randomUUID().toString());
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse login(LoginRequest request) {
        var user = accounts.findByEmail(AccountRegistration.normalize(request.email())).orElse(null);
        boolean supportedHash = user != null && user.getPassword().startsWith("{bcrypt}");
        String hash = supportedHash ? user.getPassword() : dummyHash;
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72
            || !encoder.matches(request.password(), hash) || !supportedHash) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        var approval = approvalOf(user);
        if (user.getRole() == UserRole.TEACHER && approval != TeacherApprovalStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your teacher account is awaiting admin approval.");
        }
        return AccountResponse.from(user, approval);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse current(String email) {
        var user = accounts.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return AccountResponse.from(user, approvalOf(user));
    }

    @Override
    @Transactional
    public void initializeAdmin(String email, String password) {
        var existing = accounts.findByEmail(AccountRegistration.normalize(email));
        if (existing.isPresent()) {
            if (existing.get().getRole() != UserRole.ADMIN) {
                throw new IllegalStateException("The configured admin email belongs to a different role.");
            }
            return;
        }
        registration.save(registration.prepare("EduNest Admin", email, password, UserRole.ADMIN));
    }

    private TeacherApprovalStatus approvalOf(LoginDetails user) {
        if (user.getRole() != UserRole.TEACHER) {
            return null;
        }
        return teachers.findByUserEmail(user.getEmail()).map(profile -> profile.getApprovalStatus())
            .orElse(TeacherApprovalStatus.PENDING);
    }
}
