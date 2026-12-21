package com.edunest.controller;

import com.edunest.dto.AccountResponse;
import com.edunest.dto.TeacherSignupRequest;
import com.edunest.service.TeacherService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teachers")
class TeacherController {
    private final TeacherService teachers;

    TeacherController(TeacherService teachers) {
        this.teachers = teachers;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "csrf")
    AccountResponse register(@Valid @RequestBody TeacherSignupRequest request) {
        return teachers.register(request);
    }
}
