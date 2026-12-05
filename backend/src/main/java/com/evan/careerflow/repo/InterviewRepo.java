package com.evan.careerflow.repo;

import com.evan.careerflow.models.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewRepo extends JpaRepository<Interview, Integer> {
    @Query("SELECT COUNT(i) FROM Interview i WHERE i.application.candidate.email = :email AND i.status = 'SCHEDULED'")
    long countUpcomingByCandidateEmail(String email);

    @Query("SELECT COUNT(i) FROM Interview i WHERE i.application.job.company.owner.email = :email AND i.status = 'SCHEDULED'")
    long countUpcomingByEmployerEmail(String email);
    // Fetches upcoming interviews for a specific candidate's calendar
    @Query("SELECT i FROM Interview i WHERE i.application.candidate.email = :email ORDER BY i.interviewDate ASC")
    List<Interview> findUpcomingByCandidateEmail(String email);

    // Fetches upcoming interviews for an employer's calendar across all their jobs
    @Query("SELECT i FROM Interview i WHERE i.application.job.company.owner.email = :email ORDER BY i.interviewDate ASC")
    List<Interview> findUpcomingByEmployerEmail(String email);
}