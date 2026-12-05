package com.evan.careerflow.service;

import com.evan.careerflow.dtos.ApplicationRequest;
import com.evan.careerflow.dtos.ApplicationResponse;
import com.evan.careerflow.dtos.ApplicationStatusUpdateRequest;
import com.evan.careerflow.exceptionhandling.ResourceNotFoundException;
import com.evan.careerflow.models.Application;
import com.evan.careerflow.models.ApplicationStatus;
import com.evan.careerflow.models.Job;
import com.evan.careerflow.models.User;
import com.evan.careerflow.repo.ApplicationRepo;
import com.evan.careerflow.repo.JobRepo;
import com.evan.careerflow.repo.UserRepo;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private final ApplicationRepo applicationRepo;
    private final UserRepo userRepo;
    private final JobRepo jobRepo;

    public ApplicationService(ApplicationRepo applicationRepo, UserRepo userRepo, JobRepo jobRepo) {
        this.applicationRepo = applicationRepo;
        this.userRepo = userRepo;
        this.jobRepo = jobRepo;
    }

    public List<ApplicationResponse> getAllApplications() {
        return applicationRepo.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ApplicationResponse getApplicationById(int id) {
        Application application = applicationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));
        return mapToResponse(application);
    }

    public List<ApplicationResponse> getMyApplications(String candidateEmail) {
        return applicationRepo.findByCandidateEmail(candidateEmail)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ApplicationResponse> getApplicationsByJob(int jobId, String employerEmail) {
        Job job = jobRepo.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + jobId));

        verifyJobOwnership(job, employerEmail);

        return applicationRepo.findByJobId(jobId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ApplicationResponse createApplication(ApplicationRequest request, String candidateEmail) {
        User candidate = userRepo.findByEmail(candidateEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with email: " + candidateEmail));

        Job job = jobRepo.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + request.getJobId()));

        if (!job.isActive()) {
            throw new IllegalArgumentException("This job posting is no longer accepting applications");
        }

        // Prevent duplicate applications to the same job
        boolean alreadyApplied = applicationRepo.findByCandidateEmail(candidateEmail).stream()
                .anyMatch(app -> app.getJob() != null && app.getJob().getId().equals(job.getId()));
        if (alreadyApplied) {
            throw new IllegalArgumentException("You have already applied to this job");
        }

        // Resolve resumeLink (Request override -> User profile fallback)
        String resolvedResumeLink = (request.getResumeLink() != null && !request.getResumeLink().isBlank())
                ? request.getResumeLink().trim()
                : candidate.getResumeLink();

        if (resolvedResumeLink == null || resolvedResumeLink.isBlank()) {
            throw new IllegalArgumentException("Resume link is required to apply (add it in your profile or application)");
        }

        Application application = new Application();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setNotes(request.getNotes());

        // Snapshot academic details (Request override -> User profile fallback)
        application.setTenthPercentage(
                request.getTenthPercentage() != null ? request.getTenthPercentage() : candidate.getTenthPercentage()
        );
        application.setTwelfthPercentage(
                request.getTwelfthPercentage() != null ? request.getTwelfthPercentage() : candidate.getTwelfthPercentage()
        );
        application.setHighestEducation(
                (request.getHighestEducation() != null && !request.getHighestEducation().isBlank())
                        ? request.getHighestEducation().trim()
                        : candidate.getHighestEducation()
        );
        application.setCollegeName(
                (request.getCollegeName() != null && !request.getCollegeName().isBlank())
                        ? request.getCollegeName().trim()
                        : candidate.getCollegeName()
        );
        application.setCurrentCgpa(
                request.getCurrentCgpa() != null ? request.getCurrentCgpa() : candidate.getCurrentCgpa()
        );
        application.setResumeLink(resolvedResumeLink);

        Application savedApplication = applicationRepo.save(application);
        return mapToResponse(savedApplication);
    }

    public ApplicationResponse updateApplicationStatus(int id, ApplicationStatusUpdateRequest request, String employerEmail) {
        Application existingApplication = applicationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));

        verifyJobOwnership(existingApplication.getJob(), employerEmail);

        existingApplication.setStatus(request.getStatus());
        if (request.getNotes() != null) {
            existingApplication.setNotes(request.getNotes());
        }

        Application updatedApplication = applicationRepo.save(existingApplication);
        return mapToResponse(updatedApplication);
    }

    public void deleteApplication(int id, String employerEmail) {
        Application existingApplication = applicationRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));

        verifyJobOwnership(existingApplication.getJob(), employerEmail);

        applicationRepo.delete(existingApplication);
    }

    private void verifyJobOwnership(Job job, String employerEmail) {
        if (job == null
                || job.getCompany() == null
                || job.getCompany().getOwner() == null
                || !job.getCompany().getOwner().getEmail().equalsIgnoreCase(employerEmail)) {
            throw new AccessDeniedException("You do not have permission to manage applications for this job");
        }
    }

    private ApplicationResponse mapToResponse(Application application) {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(application.getId());
        response.setStatus(application.getStatus());
        response.setAppliedAt(application.getAppliedAt());
        response.setNotes(application.getNotes());

        response.setTenthPercentage(application.getTenthPercentage());
        response.setTwelfthPercentage(application.getTwelfthPercentage());
        response.setHighestEducation(application.getHighestEducation());
        response.setCollegeName(application.getCollegeName());
        response.setCurrentCgpa(application.getCurrentCgpa());
        response.setResumeLink(application.getResumeLink());

        if (application.getCandidate() != null) {
            response.setCandidateId(application.getCandidate().getId());
            response.setCandidateName(application.getCandidate().getName());
            response.setCandidateEmail(application.getCandidate().getEmail());
        }

        if (application.getJob() != null) {
            response.setJobId(application.getJob().getId());
            response.setJobTitle(application.getJob().getTitle());
            if (application.getJob().getCompany() != null) {
                response.setCompanyName(application.getJob().getCompany().getName());
            }
        }

        return response;
    }
}