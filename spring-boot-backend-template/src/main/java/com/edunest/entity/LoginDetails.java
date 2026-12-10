	package com.edunest.entity;
	
	import jakarta.persistence.CascadeType;
	import jakarta.persistence.Column;
	import jakarta.persistence.Entity;
	import jakarta.persistence.EnumType;
	import jakarta.persistence.Enumerated;
	import jakarta.persistence.OneToOne;
	import jakarta.persistence.Table;
	import lombok.AllArgsConstructor;
	import lombok.Builder;
	import lombok.Getter;
	import lombok.NoArgsConstructor;
	import lombok.Setter;
	
	@Entity
	@Table(name = "login_details")
	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public class LoginDetails extends BaseEntity {
	    @Column(nullable = false, length = 100) 
	    private String name;
	    
	    @Column(nullable = false, unique = true, length = 150)
	    private String email;
	    
	    @Column(nullable = false, length = 255) 
	    private String password;
	    
	    @Enumerated(EnumType.STRING) 
	    @Column(nullable = false, length = 20)
	    @Builder.Default 
	    private UserRole role = UserRole.STUDENT;
	    
	    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	    private StudentProfile studentProfile;
	    
	    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	    private TeacherProfile teacherProfile;
	}
