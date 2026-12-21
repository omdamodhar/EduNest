package com.edunest.serviceimpl;

import com.edunest.dto.AccountResponse;
import com.edunest.dto.TeacherApplicationResponse;
import com.edunest.dto.TeacherSignupRequest;
import com.edunest.entity.TeacherApprovalStatus;
import com.edunest.entity.TeacherProfile;
import com.edunest.entity.UserRole;
import com.edunest.repository.TeacherProfileRepository;
import com.edunest.service.TeacherService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TeacherServiceImpl implements TeacherService {
    private final AccountRegistration registration;
    private final TeacherProfileRepository teachers;

    TeacherServiceImpl(AccountRegistration registration, TeacherProfileRepository teachers) {
        this.registration = registration;
        this.teachers = teachers;
    }

    @Override
    @Transactional
    public AccountResponse register(TeacherSignupRequest request) {
        var user = registration.prepare(request.name(), request.email(), request.password(), UserRole.TEACHER);
        user.setTeacherProfile(TeacherProfile.builder().user(user).qualification(request.qualification())
            .expertise(request.expertise()).experience(request.experience()).bio(request.bio()).build());
        return AccountResponse.from(registration.save(user), TeacherApprovalStatus.PENDING);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherApplicationResponse> pending() {
        return teachers.findByApprovalStatusOrderById(TeacherApprovalStatus.PENDING)
            .stream().map(TeacherApplicationResponse::from).toList();
    }

    @Override
    @Transactional
    public TeacherApplicationResponse approve(long profileId) {
        var teacher = teachers.findById(profileId)
            .filter(profile -> profile.getUser().getRole() == UserRole.TEACHER)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher profile not found."));
        teacher.setApprovalStatus(TeacherApprovalStatus.APPROVED);
        return TeacherApplicationResponse.from(teacher);
    }
}
