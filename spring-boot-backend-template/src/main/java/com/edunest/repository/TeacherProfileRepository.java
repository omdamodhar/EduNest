package com.edunest.repository;

import com.edunest.entity.TeacherApprovalStatus;
import com.edunest.entity.TeacherProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherProfileRepository extends JpaRepository<TeacherProfile, Long> {
    Optional<TeacherProfile> findByUserEmail(String email);
    List<TeacherProfile> findByApprovalStatusOrderById(TeacherApprovalStatus status);
}
