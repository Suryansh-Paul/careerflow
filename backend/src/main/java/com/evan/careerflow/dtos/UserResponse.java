package com.evan.careerflow.dtos;

import com.evan.careerflow.models.Role;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Integer id;
    private String name;
    private String email;
    private boolean enabled;
    private Role role;

    // --- Onboarding & Profile Completion ---
    private boolean isOnboarded;
    private int profileCompletionPercentage;

    // --- General Profile ---
    private String profileImageUrl;
    private String headline;
    private String bio;
    private String location;
    private String phoneNumber;

    // --- Candidate Fields ---
    private Double tenthPercentage;
    private Double twelfthPercentage;
    private String schoolName;
    private String highestEducation;
    private String collegeName;
    private Double currentCgpa;
    private Integer graduationYear;
    private String resumeLink;
    private String githubUrl;
    private String linkedinUrl;
    private String portfolioUrl;

    // --- Employer Fields ---
    private String recruiterTitle;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}