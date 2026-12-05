package com.evan.careerflow.dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationRequest {

    @NotNull(message = "Job ID is required")
    private Integer jobId;

    private String notes;

    // Optional overrides — if null/blank, auto-filled from Candidate's User profile
    @DecimalMin(value = "0.0", message = "10th percentage must be at least 0.0")
    @DecimalMax(value = "100.0", message = "10th percentage cannot exceed 100.0")
    private Double tenthPercentage;

    @DecimalMin(value = "0.0", message = "12th percentage must be at least 0.0")
    @DecimalMax(value = "100.0", message = "12th percentage cannot exceed 100.0")
    private Double twelfthPercentage;

    private String highestEducation;

    private String collegeName;

    @DecimalMin(value = "0.0", message = "CGPA must be at least 0.0")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10.0")
    private Double currentCgpa;

    private String resumeLink;
}