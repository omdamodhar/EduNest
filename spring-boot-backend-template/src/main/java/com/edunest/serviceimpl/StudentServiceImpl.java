package com.edunest.serviceimpl;

import com.edunest.dto.AccountResponse;
import com.edunest.dto.StudentSignupRequest;
import com.edunest.entity.StudentProfile;
import com.edunest.entity.UserRole;
import com.edunest.service.StudentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentServiceImpl implements StudentService {
    private final AccountRegistration registration;

    StudentServiceImpl(AccountRegistration registration) {
        this.registration = registration;
    }

    @Override
    @Transactional
    public AccountResponse register(StudentSignupRequest request) {
        var user = registration.prepare(request.name(), request.email(), request.password(), UserRole.STUDENT);
        user.setStudentProfile(StudentProfile.builder().user(user).phone(request.phone())
            .education(request.education()).address(request.address()).build());
        return AccountResponse.from(registration.save(user), null);
    }
}
