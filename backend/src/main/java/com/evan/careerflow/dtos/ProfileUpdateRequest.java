package com.evan.careerflow.dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProfileUpdateRequest {

    private String name;
    private String profileImageUrl;
    private String headline;
    private String bio;
    private String location;
    private String phoneNumber;
    private List<Integer> skillIds;

    // --- Candidate Academic & Links ---
    @DecimalMin(value = "0.0", message = "10th percentage must be at least 0")
    @DecimalMax(value = "100.0", message = "10th percentage cannot exceed 100")
    private Double tenthPercentage;

    @DecimalMin(value = "0.0", message = "12th percentage must be at least 0")
    @DecimalMax(value = "100.0", message = "12th percentage cannot exceed 100")
    private Double twelfthPercentage;

    private String schoolName;
    private String highestEducation;
    private String collegeName;

    @DecimalMin(value = "0.0", message = "CGPA must be at least 0")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10")
    private Double currentCgpa;

    private Integer graduationYear;
    private String resumeLink;
    private String githubUrl;
    private String linkedinUrl;
    private String portfolioUrl;

    // --- Employer Specific ---
    private String recruiterTitle;
}