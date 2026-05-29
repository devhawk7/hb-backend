package com.jobboard.controller;

import com.jobboard.dto.request.ApplyJobRequest;
import com.jobboard.dto.request.JobRequest;
import com.jobboard.dto.request.UpdateApplicationStatusRequest;
import com.jobboard.dto.response.ApiResponse;
import com.jobboard.dto.response.ApplicantResponse;
import com.jobboard.dto.response.JobResponse;
import com.jobboard.security.UserPrincipal;
import com.jobboard.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@Tag(name = "Jobs", description = "Job posting and application management")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    @Operation(summary = "Get all published jobs", description = "Retrieve all published job listings")
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job by ID", description = "Retrieve a specific job posting by ID")
    public ResponseEntity<JobResponse> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_COMPANY')")
    @Operation(summary = "Create job posting", description = "Create a new job posting (Company only)")
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody JobRequest request,
                                                 @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(jobService.createJob(request, principal.getUsername()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_COMPANY')")
    @Operation(summary = "Update job posting", description = "Update an existing job posting (Company only)")
    public ResponseEntity<JobResponse> updateJob(@PathVariable Long id,
                                                 @Valid @RequestBody JobRequest request,
                                                 @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(jobService.updateJob(id, request, principal.getUsername()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_COMPANY')")
    @Operation(summary = "Delete job posting", description = "Delete a job posting (Company only)")
    public ResponseEntity<ApiResponse> deleteJob(@PathVariable Long id,
                                                 @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        jobService.deleteJob(id, principal.getUsername());
        return ResponseEntity.ok(new ApiResponse(true, "Job deleted successfully"));
    }

    @PostMapping("/{id}/apply")
    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    @Operation(summary = "Apply to job", description = "Submit an application for a job posting (Student only)")
    public ResponseEntity<ApiResponse> applyToJob(@PathVariable("id") Long jobId,
                                                   @Valid @RequestBody ApplyJobRequest request,
                                                   @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        jobService.applyToJob(jobId, request, principal.getUsername());
        return ResponseEntity.ok(new ApiResponse(true, "Application submitted successfully"));
    }

    @GetMapping("/company/{id}/applicants")
    @PreAuthorize("hasAuthority('ROLE_COMPANY')")
    @Operation(summary = "Get job applicants", description = "Get all applicants for a specific job (Company only)")
    public ResponseEntity<List<ApplicantResponse>> getApplicants(@PathVariable("id") Long jobId,
                                                                 @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(jobService.getApplicants(jobId, principal.getUsername()));
    }

    @PatchMapping("/{jobId}/applications/{applicationId}/status")
    @PreAuthorize("hasAuthority('ROLE_COMPANY')")
    @Operation(summary = "Update application status", description = "Update the status of a job application (Company only)")
    public ResponseEntity<ApiResponse> updateApplicationStatus(
            @PathVariable Long jobId,
            @PathVariable Long applicationId,
            @Valid @RequestBody UpdateApplicationStatusRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(jobService.updateApplicationStatus(jobId, applicationId, request, principal.getUsername()));
    }
}
