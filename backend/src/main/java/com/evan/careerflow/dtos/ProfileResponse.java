package com.evan.careerflow.dtos;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProfileResponse {
    private Integer id;
    private String name;
    private String email;
    private String role;
    private boolean isOnboarded;
    private int profileCompletionPercentage;

    // --- General Profile ---
    private String profileImageUrl;
    private String headline;
    private String bio;
    private String location;
    private String phoneNumber;
    private List<String> skills;

    // --- Candidate Academic & Links ---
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

    // --- Employer Specific ---
    private String recruiterTitle;
}