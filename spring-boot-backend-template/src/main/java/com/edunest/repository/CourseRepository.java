package com.edunest.repository;

import com.edunest.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByTeacherIdOrderByIdAsc(long teacherId);
    Optional<Course> findByIdAndTeacherId(long id, long teacherId);
}
