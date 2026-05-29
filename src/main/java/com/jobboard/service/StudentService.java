package com.jobboard.service;

import com.jobboard.dto.request.StudentProfileRequest;
import com.jobboard.dto.response.StudentProfileResponse;

public interface StudentService {
    StudentProfileResponse getProfile(String studentEmail);
    StudentProfileResponse updateProfile(String studentEmail, StudentProfileRequest request);
}
