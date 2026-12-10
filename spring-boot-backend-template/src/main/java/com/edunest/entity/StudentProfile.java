package com.edunest.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student_profiles")
@Getter
@Setter 
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true) 
    private LoginDetails user;
    
    @Column(length = 20)
    private String phone;
    
    @Column(length = 255) 
    private String address;
    
    @Column(length = 150) 
    private String education;
}
