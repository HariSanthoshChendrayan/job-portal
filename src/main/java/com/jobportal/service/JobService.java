package com.jobportal.service;

import com.jobportal.dto.JobRequest;
import com.jobportal.model.Job;
import com.jobportal.model.JobType;
import com.jobportal.model.Role;
import com.jobportal.model.User;
import com.jobportal.model.WorkplaceType;
import com.jobportal.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final UserService userService;

    public JobService(JobRepository jobRepository, UserService userService) {
        this.jobRepository = jobRepository;
        this.userService = userService;
    }

    @Transactional
    public Job createJob(JobRequest request) {
        User recruiter = userService.getCurrentAuthenticatedUser();
        if (recruiter.getRole() != Role.RECRUITER && recruiter.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("Only recruiters can post jobs.");
        }

        Job job = new Job();
        mapRequestToJob(request, job);
        job.setRecruiter(recruiter);

        // If companyName wasn't specified in request, fallback to recruiter's company
        if (job.getCompanyName() == null || job.getCompanyName().isBlank()) {
            job.setCompanyName(recruiter.getCompanyName() != null ? recruiter.getCompanyName() : "Hiring Company");
        }

        return jobRepository.save(job);
    }

    @Transactional
    public Job updateJob(Long jobId, JobRequest request) {
        User recruiter = userService.getCurrentAuthenticatedUser();
        Job job = getJobById(jobId);

        if (!job.getRecruiter().getId().equals(recruiter.getId()) && recruiter.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("You do not have permission to modify this job posting.");
        }

        mapRequestToJob(request, job);
        return jobRepository.save(job);
    }

    @Transactional
    public void deleteJob(Long jobId) {
        User recruiter = userService.getCurrentAuthenticatedUser();
        Job job = getJobById(jobId);

        if (!job.getRecruiter().getId().equals(recruiter.getId()) && recruiter.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("You do not have permission to delete this job posting.");
        }

        jobRepository.delete(job);
    }

    @Transactional
    public Job toggleJobStatus(Long jobId) {
        User recruiter = userService.getCurrentAuthenticatedUser();
        Job job = getJobById(jobId);

        if (!job.getRecruiter().getId().equals(recruiter.getId()) && recruiter.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("You do not have permission to update this job's status.");
        }

        job.setIsActive(!Boolean.TRUE.equals(job.getIsActive()));
        return jobRepository.save(job);
    }

    @Transactional(readOnly = true)
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Job not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Job> getAllActiveJobs() {
        return jobRepository.findByIsActiveTrueOrderByPostedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Job> getRecruiterJobs() {
        User recruiter = userService.getCurrentAuthenticatedUser();
        return jobRepository.findByRecruiterIdOrderByPostedAtDesc(recruiter.getId());
    }

    @Transactional(readOnly = true)
    public List<Job> searchJobs(String keyword, String category, String location, JobType jobType, WorkplaceType workplaceType) {
        return jobRepository.searchJobs(
            (keyword != null && !keyword.isBlank()) ? keyword.trim() : null,
            (category != null && !category.isBlank()) ? category.trim() : null,
            (location != null && !location.isBlank()) ? location.trim() : null,
            jobType,
            workplaceType
        );
    }

    @Transactional(readOnly = true)
    public List<String> getDistinctCategories() {
        return jobRepository.findDistinctCategories();
    }

    @Transactional(readOnly = true)
    public List<String> getDistinctLocations() {
        return jobRepository.findDistinctLocations();
    }

    private void mapRequestToJob(JobRequest req, Job job) {
        job.setTitle(req.getTitle().trim());
        job.setCompanyName(req.getCompanyName().trim());
        job.setLocation(req.getLocation().trim());
        job.setWorkplaceType(req.getWorkplaceType());
        job.setJobType(req.getJobType());
        job.setCategory(req.getCategory().trim());
        job.setExperienceLevel(req.getExperienceLevel().trim());
        job.setMinSalary(req.getMinSalary());
        job.setMaxSalary(req.getMaxSalary());
        job.setCurrency(req.getCurrency() != null ? req.getCurrency() : "USD");
        job.setDescription(req.getDescription().trim());
        job.setRequirements(req.getRequirements().trim());
        job.setBenefits(req.getBenefits());
        job.setDeadline(req.getDeadline());
        if (req.getIsActive() != null) {
            job.setIsActive(req.getIsActive());
        }
    }
}
