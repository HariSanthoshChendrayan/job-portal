package com.jobportal.service;

import com.jobportal.dto.DashboardStatsResponse;
import com.jobportal.model.ApplicationStatus;
import com.jobportal.model.JobApplication;
import com.jobportal.model.Role;
import com.jobportal.model.User;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final UserService userService;

    public DashboardService(
        JobRepository jobRepository,
        JobApplicationRepository applicationRepository,
        UserService userService
    ) {
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {
        User user = userService.getCurrentAuthenticatedUser();
        DashboardStatsResponse stats = new DashboardStatsResponse();
        Map<String, Long> breakdown = new HashMap<>();

        if (user.getRole() == Role.RECRUITER) {
            stats.setTotalJobs(jobRepository.countByRecruiterId(user.getId()));
            stats.setActiveJobs(jobRepository.countByRecruiterIdAndIsActiveTrue(user.getId()));
            stats.setTotalApplications(applicationRepository.countByJobRecruiterId(user.getId()));
            stats.setShortlistedCount(applicationRepository.countByJobRecruiterIdAndStatus(user.getId(), ApplicationStatus.SHORTLISTED));
            stats.setInterviewingCount(applicationRepository.countByJobRecruiterIdAndStatus(user.getId(), ApplicationStatus.INTERVIEWING));
            stats.setOfferedCount(applicationRepository.countByJobRecruiterIdAndStatus(user.getId(), ApplicationStatus.OFFERED));

            for (ApplicationStatus status : ApplicationStatus.values()) {
                breakdown.put(status.name(), applicationRepository.countByJobRecruiterIdAndStatus(user.getId(), status));
            }
        } else {
            List<JobApplication> apps = applicationRepository.findByApplicantIdOrderByAppliedAtDesc(user.getId());
            stats.setTotalApplications(apps.size());
            stats.setTotalJobs(jobRepository.count());
            stats.setActiveJobs(jobRepository.findByIsActiveTrueOrderByPostedAtDesc().size());

            long shortlisted = 0;
            long interviewing = 0;
            long offered = 0;

            for (JobApplication app : apps) {
                breakdown.put(app.getStatus().name(), breakdown.getOrDefault(app.getStatus().name(), 0L) + 1);
                if (app.getStatus() == ApplicationStatus.SHORTLISTED) shortlisted++;
                if (app.getStatus() == ApplicationStatus.INTERVIEWING) interviewing++;
                if (app.getStatus() == ApplicationStatus.OFFERED) offered++;
            }

            stats.setShortlistedCount(shortlisted);
            stats.setInterviewingCount(interviewing);
            stats.setOfferedCount(offered);
        }

        stats.setStatusBreakdown(breakdown);
        return stats;
    }
}
