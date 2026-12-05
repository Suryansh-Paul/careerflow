package com.evan.careerflow.service;

import com.evan.careerflow.dtos.CompanyRequest;
import com.evan.careerflow.dtos.CompanyResponse;
import com.evan.careerflow.dtos.CompanySuggestionDTO;
import com.evan.careerflow.exceptionhandling.ResourceNotFoundException;
import com.evan.careerflow.models.Company;
import com.evan.careerflow.models.User;
import com.evan.careerflow.repo.CompanyRepo;
import com.evan.careerflow.repo.UserRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class CompanyService {

    private final CompanyRepo companyRepo;
    private final UserRepo userRepo;
    private final RestClient restClient;

    public CompanyService(CompanyRepo companyRepo, UserRepo userRepo) {
        this.companyRepo = companyRepo;
        this.userRepo = userRepo;
        this.restClient = RestClient.create();
    }

    // External Company Autocomplete Proxy (Clearbit Autocomplete + Hunter Logo API)
    public List<CompanySuggestionDTO> autocompleteCompanies(String query) {
        if (query == null || query.trim().length() < 2) {
            return Collections.emptyList();
        }

        try {
            Map[] results = restClient.get()
                    .uri("https://autocomplete.clearbit.com/v1/companies/suggest?query={q}", query.trim())
                    .retrieve()
                    .body(Map[].class);

            if (results == null) {
                return Collections.emptyList();
            }

            return Arrays.stream(results)
                    .filter(item -> item.get("name") != null && item.get("domain") != null)
                    .map(item -> {
                        String name = item.get("name").toString();
                        String domain = item.get("domain").toString().toLowerCase().trim();
                        String logoUrl = "https://logos.hunter.io/" + domain;
                        return new CompanySuggestionDTO(name, domain, logoUrl);
                    })
                    .toList();
        } catch (Exception e) {
            // Fail gracefully if external API is temporarily unreachable
            return Collections.emptyList();
        }
    }

    public Page<CompanyResponse> getAllCompanies(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return companyRepo.findAll(pageable).map(this::convertToResponse);
    }

    public Page<CompanyResponse> searchCompanies(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return companyRepo.searchCompanies(keyword, pageable).map(this::convertToResponse);
    }

    public CompanyResponse getCompanyById(int id) {
        Company company = companyRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));

        return convertToResponse(company);
    }

    public CompanyResponse getMyCompany(String employerEmail) {
        Company company = companyRepo.findByOwnerEmail(employerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No company registered for user: " + employerEmail));

        return convertToResponse(company);
    }

    public CompanyResponse createCompany(CompanyRequest request, String employerEmail) {
        if (companyRepo.existsByOwnerEmail(employerEmail)) {
            throw new IllegalArgumentException("Employer already has a registered company");
        }

        User owner = userRepo.findByEmail(employerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + employerEmail));

        String cleanDomain = request.getDomain().toLowerCase().trim();

        Company company = new Company();
        company.setName(request.getName().trim());
        company.setDomain(cleanDomain);
        company.setLogoUrl(
                (request.getLogoUrl() != null && !request.getLogoUrl().isBlank())
                        ? request.getLogoUrl().trim()
                        : "https://logos.hunter.io/" + cleanDomain
        );
        company.setWebsite(
                (request.getWebsite() != null && !request.getWebsite().isBlank())
                        ? request.getWebsite().trim()
                        : "https://" + cleanDomain
        );
        company.setIndustry(request.getIndustry().trim());
        company.setCompanySize(request.getCompanySize().trim());
        company.setLocation(request.getLocation().trim());
        company.setDescription(request.getDescription());
        company.setVerified(isEmailDomainMatching(employerEmail, cleanDomain));
        company.setOwner(owner);

        Company savedCompany = companyRepo.save(company);
        return convertToResponse(savedCompany);
    }

    public CompanyResponse updateCompany(int id, CompanyRequest request, String employerEmail) {
        Company company = companyRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));

        // Ownership verification
        if (company.getOwner() == null || !company.getOwner().getEmail().equalsIgnoreCase(employerEmail)) {
            throw new AccessDeniedException("You do not have permission to modify this company");
        }

        String cleanDomain = request.getDomain().toLowerCase().trim();

        company.setName(request.getName().trim());
        company.setDomain(cleanDomain);
        company.setLogoUrl(
                (request.getLogoUrl() != null && !request.getLogoUrl().isBlank())
                        ? request.getLogoUrl().trim()
                        : "https://logos.hunter.io/" + cleanDomain
        );
        company.setWebsite(
                (request.getWebsite() != null && !request.getWebsite().isBlank())
                        ? request.getWebsite().trim()
                        : "https://" + cleanDomain
        );
        company.setIndustry(request.getIndustry().trim());
        company.setCompanySize(request.getCompanySize().trim());
        company.setLocation(request.getLocation().trim());
        company.setDescription(request.getDescription());
        company.setVerified(isEmailDomainMatching(employerEmail, cleanDomain));

        Company updatedCompany = companyRepo.save(company);
        return convertToResponse(updatedCompany);
    }

    public void deleteCompany(int id, String employerEmail) {
        Company company = companyRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));

        // Ownership verification
        if (company.getOwner() == null || !company.getOwner().getEmail().equalsIgnoreCase(employerEmail)) {
            throw new AccessDeniedException("You do not have permission to delete this company");
        }

        companyRepo.delete(company);
    }

    private boolean isEmailDomainMatching(String email, String companyDomain) {
        if (email == null || !email.contains("@") || companyDomain == null) {
            return false;
        }
        String emailDomain = email.substring(email.indexOf("@") + 1).toLowerCase().trim();
        return emailDomain.equalsIgnoreCase(companyDomain);
    }

    private CompanyResponse convertToResponse(Company company) {
        CompanyResponse response = new CompanyResponse();
        response.setId(company.getId());
        response.setName(company.getName());
        response.setDomain(company.getDomain());
        response.setLogoUrl(company.getLogoUrl());
        response.setWebsite(company.getWebsite());
        response.setIndustry(company.getIndustry());
        response.setCompanySize(company.getCompanySize());
        response.setLocation(company.getLocation());
        response.setDescription(company.getDescription());
        response.setVerified(company.isVerified());

        if (company.getOwner() != null) {
            response.setOwnerId(company.getOwner().getId());
        }

        return response;
    }
}