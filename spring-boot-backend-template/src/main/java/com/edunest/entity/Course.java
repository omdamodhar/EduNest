package com.edunest.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name = "courses")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Course extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false) 
    private LoginDetails teacher;
    
    
    @Column(nullable = false, length = 150)
    private String title;
    
    @Column(columnDefinition = "TEXT") 
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2) 
    private BigDecimal price;
    
    @Column(length = 50) 
    private String duration;
    
    @Enumerated(EnumType.STRING) 
    @Column(nullable = false, length = 20)
    @Builder.Default 
    private CourseStatus status = CourseStatus.DRAFT;
    
    
    
    
    
    
    
    @Column
    private int test;
}
