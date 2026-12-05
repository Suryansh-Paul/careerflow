package com.evan.careerflow.repo;

import com.evan.careerflow.models.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepo extends JpaRepository<Application, Integer> {

    @Query("SELECT COUNT(a) FROM Application a WHERE a.candidate.email = :email")
    long countByCandidateEmail(String email);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.candidate.email = :email AND a.status = :status")
    long countByCandidateEmailAndStatus(String email, com.evan.careerflow.models.ApplicationStatus status);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.company.owner.email = :email")
    long countByEmployerEmail(String email);
    List<Application> findByCandidateEmail(String email);
    List<Application> findByJobId(Integer jobId);
}