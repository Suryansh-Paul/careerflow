package com.evan.careerflow.service;

import com.evan.careerflow.dtos.InterviewRequest;
import com.evan.careerflow.dtos.InterviewResponse;
import com.evan.careerflow.exceptionhandling.ResourceNotFoundException;
import com.evan.careerflow.models.Application;
import com.evan.careerflow.models.ApplicationStatus;
import com.evan.careerflow.models.Interview;
import com.evan.careerflow.repo.ApplicationRepo;
import com.evan.careerflow.repo.InterviewRepo;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class InterviewService {

    private final InterviewRepo interviewRepo;
    private final ApplicationRepo applicationRepo;

    public InterviewService(InterviewRepo interviewRepo, ApplicationRepo applicationRepo) {
        this.interviewRepo = interviewRepo;
        this.applicationRepo = applicationRepo;
    }

    // React Calendar Data for Candidate
    public List<InterviewResponse> getCandidateInterviews(String candidateEmail) {
        return interviewRepo.findUpcomingByCandidateEmail(candidateEmail)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // React Calendar Data for Employer
    public List<InterviewResponse> getEmployerInterviews(String employerEmail) {
        return interviewRepo.findUpcomingByEmployerEmail(employerEmail)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public InterviewResponse getInterviewById(int id, String email) {
        Interview interview = interviewRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with ID: " + id));
        return mapToResponse(interview);
    }

    public InterviewResponse createInterview(InterviewRequest request, String employerEmail){
        Application application = applicationRepo.findById(request.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + request.getApplicationId()));

        // SECURITY: Verify the employer scheduling the interview actually owns the job
        if (!application.getJob().getCompany().getOwner().getEmail().equalsIgnoreCase(employerEmail)) {
            throw new AccessDeniedException("You do not have permission to schedule interviews for this application.");
        }

        Interview interview = new Interview();
        interview.setRound(request.getRound());
        interview.setInterviewDate(request.getInterviewDate());
        interview.setMode(request.getMode());
        interview.setFeedback(request.getFeedback());
        interview.setStatus(request.getStatus());
        interview.setApplication(application);

        // AUTOMATION: Sync application status
        if (application.getStatus() != ApplicationStatus.INTERVIEW) {
            application.setStatus(ApplicationStatus.INTERVIEW);
            applicationRepo.save(application);
        }

        Interview savedInterview = interviewRepo.save(interview);
        return mapToResponse(savedInterview);
    }

    public InterviewResponse updateInterview(int id, InterviewRequest request, String employerEmail){
        Interview existingInterview = interviewRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with ID: " + id));

        // SECURITY: Verify ownership before update
        if (!existingInterview.getApplication().getJob().getCompany().getOwner().getEmail().equalsIgnoreCase(employerEmail)) {
            throw new AccessDeniedException("You do not have permission to update this interview.");
        }

        existingInterview.setRound(request.getRound());
        existingInterview.setInterviewDate(request.getInterviewDate());
        existingInterview.setMode(request.getMode());
        existingInterview.setFeedback(request.getFeedback());
        existingInterview.setStatus(request.getStatus());

        Interview updatedInterview = interviewRepo.save(existingInterview);
        return mapToResponse(updatedInterview);
    }

    public void deleteInterview(int id, String employerEmail){
        Interview interview = interviewRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with ID: " + id));

        // SECURITY: Verify ownership before delete
        if (!interview.getApplication().getJob().getCompany().getOwner().getEmail().equalsIgnoreCase(employerEmail)) {
            throw new AccessDeniedException("You do not have permission to delete this interview.");
        }

        interviewRepo.deleteById(id);
    }

    private InterviewResponse mapToResponse(Interview interview) {
        InterviewResponse response = new InterviewResponse();

        response.setId(interview.getId());
        response.setRound(interview.getRound());
        response.setInterviewDate(interview.getInterviewDate());
        response.setMode(interview.getMode());
        response.setFeedback(interview.getFeedback());
        response.setStatus(interview.getStatus());

        if (interview.getApplication() != null) {
            response.setApplicationId(interview.getApplication().getId());
            response.setCandidateName(interview.getApplication().getCandidate().getName());
            response.setJobTitle(interview.getApplication().getJob().getTitle());
            response.setCompanyName(interview.getApplication().getJob().getCompany().getName());
        }

        return response;
    }
}