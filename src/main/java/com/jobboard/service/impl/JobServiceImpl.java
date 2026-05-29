package com.jobboard.service.impl;

import com.jobboard.dto.request.ApplyJobRequest;
import com.jobboard.dto.request.JobRequest;
import com.jobboard.dto.request.UpdateApplicationStatusRequest;
import com.jobboard.dto.response.ApiResponse;
import com.jobboard.dto.response.ApplicantResponse;
import com.jobboard.dto.response.JobResponse;
import com.jobboard.entity.Application;
import com.jobboard.entity.Job;
import com.jobboard.entity.User;
import com.jobboard.exception.BadRequestException;
import com.jobboard.exception.ResourceNotFoundException;
import com.jobboard.mapper.ApplicationMapper;
import com.jobboard.mapper.JobMapper;
import com.jobboard.repository.ApplicationRepository;
import com.jobboard.repository.JobRepository;
import com.jobboard.repository.UserRepository;
import com.jobboard.service.JobService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final JobMapper jobMapper;
    private final ApplicationMapper applicationMapper;

    public JobServiceImpl(JobRepository jobRepository,
                          UserRepository userRepository,
                          ApplicationRepository applicationRepository,
                          JobMapper jobMapper,
                          ApplicationMapper applicationMapper) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.jobMapper = jobMapper;
        this.applicationMapper = applicationMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll().stream()
                .map(jobMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));
        return jobMapper.toResponse(job);
    }

    @Override
    @Transactional
    public JobResponse createJob(JobRequest request, String companyEmail) {
        User company = userRepository.findByEmail(companyEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", companyEmail));

        Job job = new Job();
        job.setCompany(company);
        job.setTitle(request.getTitle());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setCategory(request.getCategory());
        job.setDescription(request.getDescription());
        job.setPublished(true);

        return jobMapper.toResponse(jobRepository.save(job));
    }

    @Override
    @Transactional
    public JobResponse updateJob(Long id, JobRequest request, String companyEmail) {
        User company = userRepository.findByEmail(companyEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", companyEmail));
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));
        if (!job.getCompany().getId().equals(company.getId())) {
            throw new BadRequestException("Company is not authorized to update this job");
        }

        job.setTitle(request.getTitle());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setCategory(request.getCategory());
        job.setDescription(request.getDescription());
        return jobMapper.toResponse(jobRepository.save(job));
    }

    @Override
    @Transactional
    public void deleteJob(Long id, String companyEmail) {
        User company = userRepository.findByEmail(companyEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", companyEmail));
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));
        if (!job.getCompany().getId().equals(company.getId())) {
            throw new BadRequestException("Company is not authorized to delete this job");
        }
        jobRepository.delete(job);
    }

    @Override
    @Transactional
    public void applyToJob(Long jobId, ApplyJobRequest request, String studentEmail) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        applicationRepository.findByJobAndStudent(job, student).ifPresent(existing -> {
            throw new BadRequestException("Student already applied to this job");
        });

        Application application = new Application();
        application.setJob(job);
        application.setStudent(student);
        application.setCoverLetter(request.getCoverLetter());
        application.setStatus("PENDING");
        applicationRepository.save(application);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> getCompanyJobs(String companyEmail) {
        User company = userRepository.findByEmail(companyEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", companyEmail));
        return jobRepository.findByCompany(company).stream()
                .map(jobMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicantResponse> getApplicants(Long jobId, String companyEmail) {
        User company = userRepository.findByEmail(companyEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", companyEmail));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));
        if (!job.getCompany().getId().equals(company.getId())) {
            throw new BadRequestException("Company is not authorized to view applicants for this job");
        }
        return applicationRepository.findByJob(job).stream()
                .map(applicationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ApiResponse updateApplicationStatus(Long jobId, Long applicationId, UpdateApplicationStatusRequest request, String companyEmail) {
        User company = userRepository.findByEmail(companyEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", companyEmail));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));
        
        if (!job.getCompany().getId().equals(company.getId())) {
            throw new BadRequestException("Company is not authorized to update applications for this job");
        }

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));
        
        if (!application.getJob().getId().equals(jobId)) {
            throw new BadRequestException("Application does not belong to this job");
        }

        String currentStatus = application.getStatus();
        String newStatus = request.getStatus();

        // Validate status transition
        if ("WITHDRAWN".equals(currentStatus)) {
            throw new BadRequestException("Cannot update status of withdrawn application");
        }
        if ("ACCEPTED".equals(currentStatus) && "REJECTED".equals(newStatus)) {
            throw new BadRequestException("Cannot reject an already accepted application");
        }
        if ("REJECTED".equals(currentStatus) && "ACCEPTED".equals(newStatus)) {
            throw new BadRequestException("Cannot accept a previously rejected application");
        }

        application.setStatus(newStatus);
        applicationRepository.save(application);

        return new ApiResponse(true, "Application status updated to " + newStatus);
    }
}
