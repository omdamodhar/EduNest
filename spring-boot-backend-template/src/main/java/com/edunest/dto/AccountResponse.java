package com.edunest.dto;

import com.edunest.entity.LoginDetails;
import com.edunest.entity.TeacherApprovalStatus;
import com.edunest.entity.UserRole;

public record AccountResponse(Long id, String name, String email, UserRole role,
                              TeacherApprovalStatus approvalStatus) {
    public static AccountResponse from(LoginDetails user, TeacherApprovalStatus approvalStatus) {
        return new AccountResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), approvalStatus);
    }
}
