package com.evan.careerflow.controller;

import com.evan.careerflow.dtos.DashboardStatsResponse;
import com.evan.careerflow.service.DashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@CrossOrigin
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @PreAuthorize("hasAnyRole('EMPLOYER', 'CANDIDATE')")
    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsResponse> getDashboardStats(Principal principal) {
        return new ResponseEntity<>(
                dashboardService.getStats(principal.getName()),
                HttpStatus.OK
        );
    }
}