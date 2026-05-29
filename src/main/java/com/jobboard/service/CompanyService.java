package com.jobboard.service;

import com.jobboard.dto.request.CompanyProfileRequest;
import com.jobboard.dto.response.CompanyProfileResponse;

public interface CompanyService {
    CompanyProfileResponse getProfile(String companyEmail);
    CompanyProfileResponse updateProfile(String companyEmail, CompanyProfileRequest request);
}
