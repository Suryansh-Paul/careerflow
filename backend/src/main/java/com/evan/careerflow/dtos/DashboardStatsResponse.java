package com.evan.careerflow.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardStatsResponse {

    // --- Candidate Stats ---
    private long applicationsSubmitted;
    private long interviewsScheduled;
    private long activeOffers;

    // --- Employer Stats ---
    private long totalJobsPosted;
    private long totalApplicants;
    private long upcomingInterviews;
}