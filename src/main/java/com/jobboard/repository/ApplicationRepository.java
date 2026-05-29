package com.jobboard.repository;

import com.jobboard.entity.Application;
import com.jobboard.entity.Job;
import com.jobboard.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Optional<Application> findByJobAndStudent(Job job, User student);
    List<Application> findByJob(Job job);
    List<Application> findByStudent(User student);
}
