package com.evan.careerflow.dtos;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyResponse {

    private Integer id;

    private String name;

    private String domain;

    private String logoUrl;

    private String website;

    private String industry;

    private String companySize;

    private String location;

    private String description;

    private boolean verified;

    private Integer ownerId;
}