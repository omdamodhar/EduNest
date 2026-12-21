package com.edunest.service;

import com.edunest.dto.AccountResponse;
import com.edunest.dto.LoginRequest;

public interface AuthService {
    AccountResponse login(LoginRequest request);
    AccountResponse current(String email);
    void initializeAdmin(String email, String password);
}
