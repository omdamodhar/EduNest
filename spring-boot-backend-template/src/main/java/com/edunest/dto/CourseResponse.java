package com.edunest.dto;

import com.edunest.entity.Course;
import com.edunest.entity.CourseStatus;

import java.math.BigDecimal;

public record CourseResponse(Long id, String title, String description, BigDecimal price,
                             String duration, CourseStatus status, boolean free) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(course.getId(), course.getTitle(), course.getDescription(),
            course.getPrice(), course.getDuration(), course.getStatus(), course.getPrice().signum() == 0);
    }
}
