package com.edunest.controller;

import com.edunest.dto.TeacherApplicationResponse;
import com.edunest.service.TeacherService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/teachers")
class AdminTeacherController {
    private final TeacherService teachers;

    AdminTeacherController(TeacherService teachers) {
        this.teachers = teachers;
    }

    @GetMapping("/pending")
    List<TeacherApplicationResponse> pending() {
        return teachers.pending();
    }

    @PostMapping("/{profileId}/approve")
    @SecurityRequirement(name = "csrf")
    TeacherApplicationResponse approve(@PathVariable long profileId) {
        return teachers.approve(profileId);
    }
}
