package com.evan.careerflow.dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobRequest {

    @NotBlank(message = "Job title cannot be empty")
    private String title;

    @NotBlank(message = "Job description cannot be empty")
    private String description;

    @NotBlank(message = "Location cannot be empty")
    private String location;

    @NotBlank(message = "Job type cannot be empty")
    private String jobType; // e.g., "FULL_TIME", "INTERNSHIP", "CONTRACT"

    @NotBlank(message = "Work mode cannot be empty")
    private String workMode; // e.g., "REMOTE", "HYBRID", "ONSITE"

    @PositiveOrZero(message = "Minimum salary cannot be negative")
    private Double minSalary; // in LPA

    @PositiveOrZero(message = "Maximum salary cannot be negative")
    private Double maxSalary; // in LPA

    @NotBlank(message = "Experience requirement cannot be empty")
    private String experienceRequired; // e.g., "Fresher", "0-1 yrs", "1-3 yrs"

    @NotBlank(message = "Required skills cannot be empty")
    private String requiredSkills; // Comma-separated, e.g., "Java, Spring Boot, MySQL"

    @DecimalMin(value = "0.0", message = "Minimum CGPA must be at least 0.0")
    @DecimalMax(value = "10.0", message = "Minimum CGPA cannot exceed 10.0")
    private Double minCgpa;

    private LocalDate applicationDeadline;

    private Boolean active;
}