package com.jobboard.service.impl;

import com.jobboard.dto.request.CompanyProfileRequest;
import com.jobboard.dto.response.CompanyProfileResponse;
import com.jobboard.entity.CompanyProfile;
import com.jobboard.entity.User;
import com.jobboard.exception.ResourceNotFoundException;
import com.jobboard.repository.CompanyProfileRepository;
import com.jobboard.repository.UserRepository;
import com.jobboard.service.CompanyService;
import com.jobboard.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyServiceImpl implements CompanyService {

    private final UserRepository userRepository;
    private final CompanyProfileRepository profileRepository;
    private final UserMapper userMapper;

    public CompanyServiceImpl(UserRepository userRepository,
                              CompanyProfileRepository profileRepository,
                              UserMapper userMapper) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyProfileResponse getProfile(String companyEmail) {
        User user = userRepository.findByEmail(companyEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", companyEmail));
        CompanyProfile profile = profileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("CompanyProfile", "userId", user.getId()));
        return userMapper.toCompanyProfileResponse(profile);
    }

    @Override
    @Transactional
    public CompanyProfileResponse updateProfile(String companyEmail, CompanyProfileRequest request) {
        User user = userRepository.findByEmail(companyEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", companyEmail));

        CompanyProfile profile = profileRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    CompanyProfile entity = new CompanyProfile();
                    entity.setUser(user);
                    return entity;
                });

        profile.setCompanyName(request.getCompanyName());
        profile.setDescription(request.getDescription());
        profile.setWebsite(request.getWebsite());
        profile.setLocation(request.getLocation());

        CompanyProfile saved = profileRepository.save(profile);
        return userMapper.toCompanyProfileResponse(saved);
    }
}
