package com.jobboard.mapper;

import com.jobboard.dto.response.ApplicantResponse;
import com.jobboard.entity.Application;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public ApplicantResponse toResponse(Application application) {
        if (application == null) {
            return null;
        }
        ApplicantResponse response = new ApplicantResponse();
        response.setApplicationId(application.getId());
        response.setStatus(application.getStatus());
        response.setAppliedAt(application.getAppliedAt());
        if (application.getStudent() != null) {
            response.setStudentId(application.getStudent().getId());
            response.setEmail(application.getStudent().getEmail());
            response.setFirstName(application.getStudent().getFirstName());
            response.setLastName(application.getStudent().getLastName());
            response.setCoverLetter(application.getCoverLetter());
            if (application.getStudent().getStudentProfile() != null) {
                response.setCvUrl(application.getStudent().getStudentProfile().getCvUrl());
            }
        }
        return response;
    }
}
