package com.jobboard.service;

import java.util.List;

public interface AdminService {
    List<String> getUsers();
    void deleteUser(Long userId);
    void deleteJob(Long jobId);
}
