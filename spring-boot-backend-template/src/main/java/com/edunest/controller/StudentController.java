package com.edunest.controller;

import com.edunest.dto.AccountResponse;
import com.edunest.dto.StudentSignupRequest;
import com.edunest.service.StudentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
class StudentController {
    private final StudentService students;

    StudentController(StudentService students) {
        this.students = students;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "csrf")
    AccountResponse register(@Valid @RequestBody StudentSignupRequest request) {
        return students.register(request);
    }
}
