package com.jobportal;

import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class JobPortalApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Test
    void contextLoads() {
        assertTrue(userRepository.count() > 0, "Users should be initialized");
        assertTrue(jobRepository.count() > 0, "Jobs should be initialized");
        assertTrue(applicationRepository.count() > 0, "Applications should be initialized");
    }
}
