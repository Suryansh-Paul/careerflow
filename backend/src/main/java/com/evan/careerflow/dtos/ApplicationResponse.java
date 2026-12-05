package com.evan.careerflow.dtos;

import com.evan.careerflow.models.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationResponse {

    private Integer id;
    private Integer candidateId;
    private String candidateName;
    private String candidateEmail;
    private Integer jobId;
    private String jobTitle;
    private String companyName;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;
    private String notes;

    // Academic & Resume Snapshot
    private Double tenthPercentage;
    private Double twelfthPercentage;
    private String highestEducation;
    private String collegeName;
    private Double currentCgpa;
    private String resumeLink;
}