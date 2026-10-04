package com.evan.careerflow.controller;

import com.evan.careerflow.dtos.InterviewRequest;
import com.evan.careerflow.dtos.InterviewResponse;
import com.evan.careerflow.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    // Fetch Candidate's Calendar Schedule
    @PreAuthorize("hasRole('CANDIDATE')")
    @GetMapping("/interviews/candidate")
    public ResponseEntity<List<InterviewResponse>> getCandidateSchedule(Principal principal){
        return new ResponseEntity<>(
                interviewService.getCandidateInterviews(principal.getName()),
                HttpStatus.OK
        );
    }

    // Fetch Employer's Calendar Schedule
    @PreAuthorize("hasRole('EMPLOYER')")
    @GetMapping("/interviews/employer")
    public ResponseEntity<List<InterviewResponse>> getEmployerSchedule(Principal principal){
        return new ResponseEntity<>(
                interviewService.getEmployerInterviews(principal.getName()),
                HttpStatus.OK
        );
    }

    @GetMapping("/interview/{id}")
    public ResponseEntity<InterviewResponse> getInterviewById(@PathVariable int id, Principal principal){
        return new ResponseEntity<>(
                interviewService.getInterviewById(id, principal.getName()),
                HttpStatus.OK
        );
    }

    // Only Employers can schedule an interview
    @PreAuthorize("hasRole('EMPLOYER')")
    @PostMapping("/interview")
    public ResponseEntity<InterviewResponse> createInterview(
            @Valid @RequestBody InterviewRequest request,
            Principal principal){

        InterviewResponse savedInterview = interviewService.createInterview(request, principal.getName());
        return new ResponseEntity<>(
                savedInterview,
                HttpStatus.CREATED
        );
    }

    // Only Employers can update an interview
    @PreAuthorize("hasRole('EMPLOYER')")
    @PutMapping("/interview/{id}")
    public ResponseEntity<InterviewResponse> updateInterview(
            @PathVariable int id,
            @Valid @RequestBody InterviewRequest request,
            Principal principal){

        InterviewResponse updatedInterview = interviewService.updateInterview(id, request, principal.getName());
        return new ResponseEntity<>(
                updatedInterview,
                HttpStatus.OK
        );
    }

    // Only Employers can delete an interview
    @PreAuthorize("hasRole('EMPLOYER')")
    @DeleteMapping("/interview/{id}")
    public ResponseEntity<String> deleteInterview(@PathVariable int id, Principal principal){
        interviewService.deleteInterview(id, principal.getName());
        return new ResponseEntity<>(
                "Interview deleted successfully",
                HttpStatus.OK
        );
    }
}