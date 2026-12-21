package com.edunest.service;

import com.edunest.dto.AccountResponse;
import com.edunest.dto.TeacherSignupRequest;
import com.edunest.dto.TeacherApplicationResponse;

import java.util.List;

public interface TeacherService {
    AccountResponse register(TeacherSignupRequest request);
    List<TeacherApplicationResponse> pending();
    TeacherApplicationResponse approve(long profileId);
}
