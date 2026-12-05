package com.evan.careerflow.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "job")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(nullable = false)
    private String location;

    @Column(name = "job_type", nullable = false)
    private String jobType; // e.g., "FULL_TIME", "INTERNSHIP", "CONTRACT"

    @Column(name = "work_mode", nullable = false)
    private String workMode; // e.g., "REMOTE", "HYBRID", "ONSITE"

    @Column(name = "min_salary")
    private Double minSalary; // in LPA

    @Column(name = "max_salary")
    private Double maxSalary; // in LPA

    @Column(name = "experience_required")
    private String experienceRequired; // e.g., "0-1 yrs", "1-3 yrs", "Fresher"

    @Column(name = "required_skills", length = 500)
    private String requiredSkills; // Comma-separated, e.g., "Java, Spring Boot, MySQL"

    @Column(name = "min_cgpa")
    private Double minCgpa; // Optional eligibility cutoff

    @Column(name = "application_deadline")
    private LocalDate applicationDeadline;

    @Column(nullable = false)
    private boolean active = true;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @OneToMany(mappedBy = "job")
    private List<Application> applications;

    @PrePersist
    public void create() {
        createdAt = LocalDateTime.now();
    }
}