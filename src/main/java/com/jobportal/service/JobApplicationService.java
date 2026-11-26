package com.jobportal.service;

import com.jobportal.dto.StatusUpdateRequest;
import com.jobportal.model.ApplicationStatus;
import com.jobportal.model.Job;
import com.jobportal.model.JobApplication;
import com.jobportal.model.Role;
import com.jobportal.model.User;
import com.jobportal.repository.JobApplicationRepository;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobService jobService;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    public JobApplicationService(
        JobApplicationRepository applicationRepository,
        JobService jobService,
        UserService userService,
        FileStorageService fileStorageService
    ) {
        this.applicationRepository = applicationRepository;
        this.jobService = jobService;
        this.userService = userService;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public JobApplication applyForJob(Long jobId, String coverLetter, MultipartFile resumeFile) {
        User applicant = userService.getCurrentAuthenticatedUser();
        if (applicant.getRole() != Role.JOB_SEEKER && applicant.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("Only job seekers can apply for jobs.");
        }

        Job job = jobService.getJobById(jobId);
        if (!Boolean.TRUE.equals(job.getIsActive())) {
            throw new IllegalStateException("This job posting is closed and no longer accepting applications.");
        }

        if (applicationRepository.existsByJobIdAndApplicantId(jobId, applicant.getId())) {
            throw new IllegalArgumentException("You have already submitted an application for this job.");
        }

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setApplicant(applicant);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setCoverLetter(coverLetter);

        // Store Resume File if provided
        if (resumeFile != null && !resumeFile.isEmpty()) {
            FileStorageService.StoredFileMeta meta = fileStorageService.storeFile(resumeFile);
            application.setResumeFileName(meta.getFileName());
            application.setResumeFilePath(meta.getFilePath());
            application.setResumeFileSize(meta.getFileSize());
        }

        return applicationRepository.save(application);
    }

    @Transactional
    public void withdrawApplication(Long applicationId) {
        User applicant = userService.getCurrentAuthenticatedUser();
        JobApplication application = getApplicationById(applicationId);

        if (!application.getApplicant().getId().equals(applicant.getId()) && applicant.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("You can only withdraw your own applications.");
        }

        // Delete resume file if exists
        if (application.getResumeFilePath() != null) {
            fileStorageService.deleteFile(application.getResumeFilePath());
        }

        applicationRepository.delete(application);
    }

    @Transactional
    public JobApplication updateApplicationStatus(Long applicationId, StatusUpdateRequest request) {
        User recruiter = userService.getCurrentAuthenticatedUser();
        JobApplication application = getApplicationById(applicationId);

        // Verify that the job belongs to this recruiter
        Job job = application.getJob();
        if (!job.getRecruiter().getId().equals(recruiter.getId()) && recruiter.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("You do not have permission to manage applications for this job.");
        }

        application.setStatus(request.getStatus());
        if (request.getRecruiterNotes() != null) {
            application.setRecruiterNotes(request.getRecruiterNotes());
        }

        return applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public List<JobApplication> getMyApplications() {
        User applicant = userService.getCurrentAuthenticatedUser();
        return applicationRepository.findByApplicantIdOrderByAppliedAtDesc(applicant.getId());
    }

    @Transactional(readOnly = true)
    public List<JobApplication> getApplicationsForJob(Long jobId) {
        User recruiter = userService.getCurrentAuthenticatedUser();
        Job job = jobService.getJobById(jobId);

        if (!job.getRecruiter().getId().equals(recruiter.getId()) && recruiter.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("You do not have permission to view applicants for this job.");
        }

        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId);
    }

    @Transactional(readOnly = true)
    public List<JobApplication> getRecruiterApplications(ApplicationStatus status, Long jobId) {
        User recruiter = userService.getCurrentAuthenticatedUser();
        return applicationRepository.filterRecruiterApplications(recruiter.getId(), status, jobId);
    }

    @Transactional(readOnly = true)
    public JobApplication getApplicationById(Long id) {
        return applicationRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Job application not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Resource getResumeResource(Long applicationId) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        JobApplication application = getApplicationById(applicationId);

        boolean isApplicant = application.getApplicant().getId().equals(currentUser.getId());
        boolean isRecruiter = application.getJob().getRecruiter().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isApplicant && !isRecruiter && !isAdmin) {
            throw new org.springframework.security.access.AccessDeniedException("You are not authorized to access this resume.");
        }

        if (application.getResumeFilePath() == null || application.getResumeFilePath().isBlank()) {
            throw new IllegalArgumentException("No resume file was uploaded for this application.");
        }

        return fileStorageService.loadFileAsResource(application.getResumeFilePath());
    }
}
