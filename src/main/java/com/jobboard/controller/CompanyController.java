package com.jobboard.controller;

import com.jobboard.dto.request.CompanyProfileRequest;
import com.jobboard.dto.response.CompanyProfileResponse;
import com.jobboard.dto.response.JobResponse;
import com.jobboard.security.UserPrincipal;
import com.jobboard.service.CompanyService;
import com.jobboard.service.JobService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/company")
public class CompanyController {

    private final CompanyService companyService;
    private final JobService jobService;

    public CompanyController(CompanyService companyService, JobService jobService) {
        this.companyService = companyService;
        this.jobService = jobService;
    }

    @GetMapping("/profile")
    @PreAuthorize("hasAuthority('ROLE_COMPANY')")
    public ResponseEntity<CompanyProfileResponse> getProfile(@Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(companyService.getProfile(principal.getUsername()));
    }

    @PutMapping("/profile")
    @PreAuthorize("hasAuthority('ROLE_COMPANY')")
    public ResponseEntity<CompanyProfileResponse> updateProfile(@Valid @RequestBody CompanyProfileRequest request,
                                                                @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(companyService.updateProfile(principal.getUsername(), request));
    }

    @GetMapping("/jobs")
    @PreAuthorize("hasAuthority('ROLE_COMPANY')")
    public ResponseEntity<List<JobResponse>> getMyJobs(@Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(jobService.getCompanyJobs(principal.getUsername()));
    }
}
