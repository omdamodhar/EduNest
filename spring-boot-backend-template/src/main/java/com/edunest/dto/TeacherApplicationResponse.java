package com.edunest.dto;

import com.edunest.entity.TeacherApprovalStatus;
import com.edunest.entity.TeacherProfile;

public record TeacherApplicationResponse(Long profileId, String name, String email, String qualification,
                                         String expertise, Integer experience, String bio,
                                         TeacherApprovalStatus approvalStatus) {
    public static TeacherApplicationResponse from(TeacherProfile profile) {
        var user = profile.getUser();
        return new TeacherApplicationResponse(profile.getId(), user.getName(), user.getEmail(),
            profile.getQualification(), profile.getExpertise(), profile.getExperience(),
            profile.getBio(), profile.getApprovalStatus());
    }
}
