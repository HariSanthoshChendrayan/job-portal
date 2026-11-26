package com.jobportal.controller;

import com.jobportal.dto.ApiResponse;
import com.jobportal.dto.StatusUpdateRequest;
import com.jobportal.model.ApplicationStatus;
import com.jobportal.model.JobApplication;
import com.jobportal.service.JobApplicationService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final JobApplicationService applicationService;

    public ApplicationController(JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping(value = "/apply", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @PreAuthorize("hasAnyRole('JOB_SEEKER', 'ADMIN')")
    public ResponseEntity<ApiResponse<JobApplication>> applyForJob(
        @RequestParam("jobId") Long jobId,
        @RequestParam(value = "coverLetter", required = false) String coverLetter,
        @RequestParam(value = "resume", required = false) MultipartFile resume
    ) {
        JobApplication application = applicationService.applyForJob(jobId, coverLetter, resume);
        return ResponseEntity.ok(ApiResponse.success("Application submitted successfully!", application));
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasAnyRole('JOB_SEEKER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<JobApplication>>> getMyApplications() {
        List<JobApplication> apps = applicationService.getMyApplications();
        return ResponseEntity.ok(ApiResponse.success("Applications retrieved successfully", apps));
    }

    @DeleteMapping("/{id}/withdraw")
    @PreAuthorize("hasAnyRole('JOB_SEEKER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> withdrawApplication(@PathVariable Long id) {
        applicationService.withdrawApplication(id);
        return ResponseEntity.ok(ApiResponse.success("Application withdrawn successfully."));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<JobApplication>>> getApplicationsForJob(@PathVariable Long jobId) {
        List<JobApplication> apps = applicationService.getApplicationsForJob(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job applicants retrieved", apps));
    }

    @GetMapping("/recruiter/all")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<JobApplication>>> getRecruiterApplications(
        @RequestParam(required = false) ApplicationStatus status,
        @RequestParam(required = false) Long jobId
    ) {
        List<JobApplication> apps = applicationService.getRecruiterApplications(status, jobId);
        return ResponseEntity.ok(ApiResponse.success("Recruiter applicants retrieved", apps));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<ApiResponse<JobApplication>> updateStatus(
        @PathVariable Long id,
        @Valid @RequestBody StatusUpdateRequest request
    ) {
        JobApplication updated = applicationService.updateApplicationStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Candidate status updated to " + updated.getStatus().getDisplayName(), updated));
    }

    @GetMapping("/{id}/resume")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id) {
        JobApplication application = applicationService.getApplicationById(id);
        Resource resource = applicationService.getResumeResource(id);

        String contentType = "application/octet-stream";
        String fileName = application.getResumeFileName() != null ? application.getResumeFileName() : "resume.pdf";
        if (fileName.toLowerCase().endsWith(".pdf")) {
            contentType = "application/pdf";
        }

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(contentType))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
            .body(resource);
    }
}
