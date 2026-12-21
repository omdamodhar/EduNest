package com.edunest.serviceimpl;

import com.edunest.dto.CourseRequest;
import com.edunest.dto.CourseResponse;
import com.edunest.entity.Course;
import com.edunest.entity.LoginDetails;
import com.edunest.entity.TeacherApprovalStatus;
import com.edunest.entity.TeacherProfile;
import com.edunest.entity.UserRole;
import com.edunest.repository.CourseRepository;
import com.edunest.repository.TeacherProfileRepository;
import com.edunest.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
class CourseServiceImpl implements CourseService {
    private final CourseRepository courses;
    private final TeacherProfileRepository teachers;

    CourseServiceImpl(CourseRepository courses, TeacherProfileRepository teachers) {
        this.courses = courses;
        this.teachers = teachers;
    }

    @Override
    @Transactional
    public CourseResponse create(String email, CourseRequest request) {
        Course course = Course.builder().teacher(approvedTeacher(email)).build();
        apply(course, request);
        return CourseResponse.from(courses.save(course));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> list(String email) {
        return courses.findByTeacherIdOrderByIdAsc(approvedTeacher(email).getId())
            .stream().map(CourseResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse get(String email, long id) {
        return CourseResponse.from(ownedCourse(email, id));
    }

    @Override
    @Transactional
    public CourseResponse update(String email, long id, CourseRequest request) {
        Course course = ownedCourse(email, id);
        apply(course, request);
        return CourseResponse.from(course);
    }

    @Override
    @Transactional
    public void delete(String email, long id) {
        courses.delete(ownedCourse(email, id));
    }

    private LoginDetails approvedTeacher(String email) {
        return teachers.findByUserEmail(email)
            .filter(profile -> profile.getApprovalStatus() == TeacherApprovalStatus.APPROVED)
            .map(TeacherProfile::getUser)
            .filter(user -> user.getRole() == UserRole.TEACHER)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Course management requires an approved teacher account."));
    }

    private Course ownedCourse(String email, long id) {
        return courses.findByIdAndTeacherId(id, approvedTeacher(email).getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found."));
    }

    private static void apply(Course course, CourseRequest request) {
        course.setTitle(request.title().strip());
        course.setDescription(request.description());
        course.setPrice(request.price());
        course.setDuration(request.duration());
        if (request.status() != null) {
            course.setStatus(request.status());
        }
    }
}
