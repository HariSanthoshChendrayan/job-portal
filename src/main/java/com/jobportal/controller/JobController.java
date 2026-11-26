package com.jobportal.controller;

import com.jobportal.dto.ApiResponse;
import com.jobportal.dto.JobRequest;
import com.jobportal.model.Job;
import com.jobportal.model.JobType;
import com.jobportal.model.WorkplaceType;
import com.jobportal.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Job>>> searchJobs(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String location,
        @RequestParam(required = false) JobType jobType,
        @RequestParam(required = false) WorkplaceType workplaceType
    ) {
        List<Job> jobs = jobService.searchJobs(keyword, category, location, jobType, workplaceType);
        return ResponseEntity.ok(ApiResponse.success("Jobs fetched successfully", jobs));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Job>> getJobById(@PathVariable Long id) {
        Job job = jobService.getJobById(id);
        return ResponseEntity.ok(ApiResponse.success("Job details fetched successfully", job));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> getCategories() {
        return ResponseEntity.ok(ApiResponse.success("Categories fetched", jobService.getDistinctCategories()));
    }

    @GetMapping("/locations")
    public ResponseEntity<ApiResponse<List<String>>> getLocations() {
        return ResponseEntity.ok(ApiResponse.success("Locations fetched", jobService.getDistinctLocations()));
    }

    @GetMapping("/my-jobs")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<Job>>> getRecruiterJobs() {
        List<Job> jobs = jobService.getRecruiterJobs();
        return ResponseEntity.ok(ApiResponse.success("Recruiter jobs retrieved", jobs));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Job>> createJob(@Valid @RequestBody JobRequest request) {
        Job created = jobService.createJob(request);
        return ResponseEntity.ok(ApiResponse.success("Job posting created successfully!", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Job>> updateJob(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        Job updated = jobService.updateJob(id, request);
        return ResponseEntity.ok(ApiResponse.success("Job posting updated successfully!", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
        return ResponseEntity.ok(ApiResponse.success("Job posting deleted successfully."));
    }

    @PutMapping("/{id}/toggle-status")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Job>> toggleJobStatus(@PathVariable Long id) {
        Job updated = jobService.toggleJobStatus(id);
        String status = Boolean.TRUE.equals(updated.getIsActive()) ? "opened" : "closed";
        return ResponseEntity.ok(ApiResponse.success("Job listing is now " + status, updated));
    }
}
