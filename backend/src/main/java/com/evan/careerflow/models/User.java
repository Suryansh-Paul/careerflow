package com.evan.careerflow.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private boolean enabled = true; // Server controlled

    @Enumerated(EnumType.STRING)
    private Role role;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // --- General Profile & Onboarding Fields ---

    @Column(name = "is_onboarded", nullable = false)
    private boolean isOnboarded = false;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    private String headline;

    @Column(columnDefinition = "TEXT")
    private String bio;

    private String location;

    @Column(name = "phone_number")
    private String phoneNumber;

    // --- Candidate Academic & Auto-Fill Application Fields ---

    @Column(name = "tenth_percentage")
    private Double tenthPercentage;

    @Column(name = "twelfth_percentage")
    private Double twelfthPercentage;

    @Column(name = "school_name")
    private String schoolName; // 10th / 12th Higher Secondary School

    @Column(name = "highest_education")
    private String highestEducation; // e.g., "B.Tech", "M.Tech", "BCA", "MCA", "MBA"

    @Column(name = "college_name")
    private String collegeName;

    @Column(name = "current_cgpa")
    private Double currentCgpa;

    @Column(name = "graduation_year")
    private Integer graduationYear;

    @Column(name = "resume_link")
    private String resumeLink; // Working Google Drive / PDF link

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Column(name = "portfolio_url")
    private String portfolioUrl;

    // --- Employer Specific Onboarding Fields ---

    @Column(name = "recruiter_title")
    private String recruiterTitle; // e.g., "Hiring Manager", "Technical Recruiter"

    // --- Relationships ---

    @OneToMany(mappedBy = "candidate")
    private List<Application> applications;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Resume> resumes;

    @ManyToMany
    @JoinTable(
            name = "user_skills",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> skills;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}