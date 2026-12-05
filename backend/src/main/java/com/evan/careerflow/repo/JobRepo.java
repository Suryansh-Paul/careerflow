package com.evan.careerflow.repo;

import com.evan.careerflow.models.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JobRepo extends JpaRepository<Job, Integer> {
    long countByCompanyOwnerEmail(String email);
    @Query("""
            SELECT j FROM Job j
            WHERE LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(j.location) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Job> searchJobs(String keyword, Pageable pageable);

}