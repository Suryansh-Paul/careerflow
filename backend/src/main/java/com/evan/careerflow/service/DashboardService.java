package com.evan.careerflow.service;

import com.evan.careerflow.dtos.DashboardStatsResponse;
import com.evan.careerflow.exceptionhandling.ResourceNotFoundException;
import com.evan.careerflow.models.ApplicationStatus;
import com.evan.careerflow.models.Role;
import com.evan.careerflow.models.User;
import com.evan.careerflow.repo.ApplicationRepo;
import com.evan.careerflow.repo.InterviewRepo;
import com.evan.careerflow.repo.JobRepo;
import com.evan.careerflow.repo.UserRepo;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final UserRepo userRepo;
    private final JobRepo jobRepo;
    private final ApplicationRepo applicationRepo;
    private final InterviewRepo interviewRepo;

    public DashboardService(UserRepo userRepo, JobRepo jobRepo, ApplicationRepo applicationRepo, InterviewRepo interviewRepo) {
        this.userRepo = userRepo;
        this.jobRepo = jobRepo;
        this.applicationRepo = applicationRepo;
        this.interviewRepo = interviewRepo;
    }

    public DashboardStatsResponse getStats(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        DashboardStatsResponse stats = new DashboardStatsResponse();

        if (user.getRole() == Role.EMPLOYER) {
            stats.setTotalJobsPosted(jobRepo.countByCompanyOwnerEmail(email));
            stats.setTotalApplicants(applicationRepo.countByEmployerEmail(email));
            stats.setUpcomingInterviews(interviewRepo.countUpcomingByEmployerEmail(email));
        }
        else if (user.getRole() == Role.CANDIDATE) {
            stats.setApplicationsSubmitted(applicationRepo.countByCandidateEmail(email));
            stats.setInterviewsScheduled(interviewRepo.countUpcomingByCandidateEmail(email));
            stats.setActiveOffers(applicationRepo.countByCandidateEmailAndStatus(email, ApplicationStatus.OFFER));
        }

        return stats;
    }
}