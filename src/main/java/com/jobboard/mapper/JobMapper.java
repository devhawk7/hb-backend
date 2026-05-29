package com.jobboard.mapper;

import com.jobboard.dto.response.JobResponse;
import com.jobboard.entity.Job;
import org.springframework.stereotype.Component;

@Component
public class JobMapper {

    public JobResponse toResponse(Job job) {
        if (job == null) {
            return null;
        }
        JobResponse response = new JobResponse();
        response.setId(job.getId());
        response.setTitle(job.getTitle());
        response.setLocation(job.getLocation());
        response.setEmploymentType(job.getEmploymentType());
        response.setDescription(job.getDescription());
        response.setCategory(job.getCategory());
        response.setCreatedAt(job.getCreatedAt());
        response.setPublished(job.getPublished());
        if (job.getCompany() != null && job.getCompany().getCompanyProfile() != null) {
            response.setCompanyName(job.getCompany().getCompanyProfile().getCompanyName());
        }
        return response;
    }
}
