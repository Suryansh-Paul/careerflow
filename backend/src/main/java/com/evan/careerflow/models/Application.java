package com.evan.careerflow.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "application")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "candidate_id")
    private User candidate;

    @ManyToOne
    @JoinColumn(name = "job_id")
    private Job job;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    private LocalDateTime appliedAt;

    @Column(columnDefinition = "TEXT")
    private String notes; // Cover note / message to employer

    // --- Snapshot of Candidate Academic & Resume Details at Time of Applying ---

    @Column(name = "tenth_percentage")
    private Double tenthPercentage;

    @Column(name = "twelfth_percentage")
    private Double twelfthPercentage;

    @Column(name = "highest_education")
    private String highestEducation; // e.g., "B.Tech", "M.Tech"

    @Column(name = "college_name")
    private String collegeName;

    @Column(name = "current_cgpa")
    private Double currentCgpa;

    @Column(name = "resume_link", nullable = false)
    private String resumeLink;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL)
    private List<Interview> interviews;

    @PrePersist
    public void create() {
        appliedAt = LocalDateTime.now();
    }
}