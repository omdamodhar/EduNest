package com.edunest.service;

import com.edunest.dto.CourseRequest;
import com.edunest.dto.CourseResponse;

import java.util.List;

public interface CourseService {
    CourseResponse create(String email, CourseRequest request);
    List<CourseResponse> list(String email);
    CourseResponse get(String email, long id);
    CourseResponse update(String email, long id, CourseRequest request);
    void delete(String email, long id);
}
