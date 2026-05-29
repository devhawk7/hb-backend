package com.jobboard.mapper;

import com.jobboard.dto.response.CompanyProfileResponse;
import com.jobboard.dto.response.StudentProfileResponse;
import com.jobboard.entity.CompanyProfile;
import com.jobboard.entity.StudentProfile;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public StudentProfileResponse toStudentProfileResponse(StudentProfile profile) {
        if (profile == null) {
            return null;
        }
        StudentProfileResponse response = new StudentProfileResponse();
        response.setId(profile.getId());
        response.setUniversity(profile.getUniversity());
        response.setMajor(profile.getMajor());
        response.setGraduationYear(profile.getGraduationYear());
        response.setAbout(profile.getAbout());
        response.setCvUrl(profile.getCvUrl());
        if (profile.getUser() != null) {
            response.setEmail(profile.getUser().getEmail());
            response.setFirstName(profile.getUser().getFirstName());
            response.setLastName(profile.getUser().getLastName());
        }
        return response;
    }

    public CompanyProfileResponse toCompanyProfileResponse(CompanyProfile profile) {
        if (profile == null) {
            return null;
        }
        CompanyProfileResponse response = new CompanyProfileResponse();
        response.setId(profile.getId());
        response.setCompanyName(profile.getCompanyName());
        response.setDescription(profile.getDescription());
        response.setWebsite(profile.getWebsite());
        response.setLocation(profile.getLocation());
        if (profile.getUser() != null) {
            response.setEmail(profile.getUser().getEmail());
            response.setFirstName(profile.getUser().getFirstName());
            response.setLastName(profile.getUser().getLastName());
        }
        return response;
    }
}
