package com.edunest.controller;

import com.edunest.dto.CourseRequest;
import com.edunest.dto.CourseResponse;
import com.edunest.service.CourseService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@Tag(name = "Teacher Courses", description = "Manage courses owned by the signed-in approved teacher.")
class CourseController {
    private final CourseService courses;

    CourseController(CourseService courses) {
        this.courses = courses;
    }

    @PostMapping
    @SecurityRequirement(name = "csrf")
    ResponseEntity<CourseResponse> create(Principal principal, @Valid @RequestBody CourseRequest request) {
        CourseResponse course = courses.create(principal.getName(), request);
        return ResponseEntity.created(URI.create("/api/courses/" + course.id())).body(course);
    }

    @GetMapping
    List<CourseResponse> list(Principal principal) {
        return courses.list(principal.getName());
    }

    @GetMapping("/{id}")
    CourseResponse get(Principal principal, @PathVariable long id) {
        return courses.get(principal.getName(), id);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "csrf")
    CourseResponse update(Principal principal, @PathVariable long id, @Valid @RequestBody CourseRequest request) {
        return courses.update(principal.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "csrf")
    ResponseEntity<Void> delete(Principal principal, @PathVariable long id) {
        courses.delete(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
