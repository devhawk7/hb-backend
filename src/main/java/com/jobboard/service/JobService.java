package com.jobboard.service;

import com.jobboard.dto.request.ApplyJobRequest;
import com.jobboard.dto.request.JobRequest;
import com.jobboard.dto.request.UpdateApplicationStatusRequest;
import com.jobboard.dto.response.ApplicantResponse;
import com.jobboard.dto.response.ApiResponse;
import com.jobboard.dto.response.JobResponse;

import java.util.List;

public interface JobService {
    List<JobResponse> getAllJobs();
    JobResponse getJobById(Long id);
    JobResponse createJob(JobRequest request, String companyEmail);
    JobResponse updateJob(Long id, JobRequest request, String companyEmail);
    void deleteJob(Long id, String companyEmail);
    void applyToJob(Long jobId, ApplyJobRequest request, String studentEmail);
    List<JobResponse> getCompanyJobs(String companyEmail);
    List<ApplicantResponse> getApplicants(Long jobId, String companyEmail);
    ApiResponse updateApplicationStatus(Long jobId, Long applicationId, UpdateApplicationStatusRequest request, String companyEmail);
}
