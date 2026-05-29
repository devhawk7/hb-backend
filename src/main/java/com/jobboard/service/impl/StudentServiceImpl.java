package com.jobboard.service.impl;

import com.jobboard.dto.request.StudentProfileRequest;
import com.jobboard.dto.response.StudentProfileResponse;
import com.jobboard.entity.StudentProfile;
import com.jobboard.entity.User;
import com.jobboard.exception.ResourceNotFoundException;
import com.jobboard.repository.StudentProfileRepository;
import com.jobboard.repository.UserRepository;
import com.jobboard.service.StudentService;
import com.jobboard.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentServiceImpl implements StudentService {

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final UserMapper userMapper;

    public StudentServiceImpl(UserRepository userRepository,
                              StudentProfileRepository profileRepository,
                              UserMapper userMapper) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(String studentEmail) {
        User user = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));
        StudentProfile profile = profileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("StudentProfile", "userId", user.getId()));
        return userMapper.toStudentProfileResponse(profile);
    }

    @Override
    @Transactional
    public StudentProfileResponse updateProfile(String studentEmail, StudentProfileRequest request) {
        User user = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        StudentProfile profile = profileRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    StudentProfile entity = new StudentProfile();
                    entity.setUser(user);
                    return entity;
                });

        profile.setUniversity(request.getUniversity());
        profile.setMajor(request.getMajor());
        profile.setGraduationYear(request.getGraduationYear());
        profile.setAbout(request.getAbout());
        profile.setCvUrl(request.getCvUrl());

        StudentProfile saved = profileRepository.save(profile);
        return userMapper.toStudentProfileResponse(saved);
    }
}
