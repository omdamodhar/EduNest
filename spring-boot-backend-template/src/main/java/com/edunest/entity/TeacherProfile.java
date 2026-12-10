package com.edunest.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity 
@Table(name = "teacher_profiles")
@Getter 
@Setter 
@Builder
@NoArgsConstructor 
@AllArgsConstructor
public class TeacherProfile extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true) 
    private LoginDetails user;
    
    @Column(length = 150) 
    private String qualification;
    
    @Column(length = 150) 
    private String expertise;
    private Integer experience;
    
    @Column(columnDefinition = "TEXT") 
    private String bio;
}
