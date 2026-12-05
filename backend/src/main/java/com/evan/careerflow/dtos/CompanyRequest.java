package com.evan.careerflow.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyRequest {

    @NotBlank(message = "Company name cannot be empty")
    private String name;

    @NotBlank(message = "Company domain is required (please select a valid company from the dropdown)")
    private String domain;

    private String logoUrl;

    private String website;

    @NotBlank(message = "Industry cannot be empty")
    private String industry;

    @NotBlank(message = "Company size cannot be empty")
    private String companySize; // e.g., "1-10", "11-50", "51-200", "200+"

    @NotBlank(message = "Location cannot be empty")
    private String location;

    private String description;
}