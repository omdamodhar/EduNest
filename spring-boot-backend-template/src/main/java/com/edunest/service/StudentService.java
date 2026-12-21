package com.edunest.service;

import com.edunest.dto.AccountResponse;
import com.edunest.dto.StudentSignupRequest;

public interface StudentService {
    AccountResponse register(StudentSignupRequest request);
}
