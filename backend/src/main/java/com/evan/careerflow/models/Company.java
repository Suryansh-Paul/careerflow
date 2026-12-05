package com.evan.careerflow.models;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "company")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String domain; // Populated strictly from Company Autocomplete API (e.g., "google.com")

    @Column(name = "logo_url")
    private String logoUrl; // Auto-populated (e.g., "https://logos.hunter.io/google.com")

    private String website;

    private String industry;

    @Column(name = "company_size")
    private String companySize; // e.g., "1-10", "11-50", "51-200", "200+"

    private String location;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private boolean verified = false; // Auto-set to true if employer email domain matches company domain

    @OneToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL)
    private List<Job> jobs;
}