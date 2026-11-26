package com.jobportal.repository;

import com.jobportal.model.ApplicationStatus;
import com.jobportal.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByApplicantIdOrderByAppliedAtDesc(Long applicantId);

    List<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId);

    List<JobApplication> findByJobRecruiterIdOrderByAppliedAtDesc(Long recruiterId);

    Optional<JobApplication> findByJobIdAndApplicantId(Long jobId, Long applicantId);

    boolean existsByJobIdAndApplicantId(Long jobId, Long applicantId);

    long countByApplicantId(Long applicantId);

    long countByJobRecruiterId(Long recruiterId);

    long countByJobRecruiterIdAndStatus(Long recruiterId, ApplicationStatus status);

    @Query("SELECT ja FROM JobApplication ja WHERE ja.job.recruiter.id = :recruiterId " +
           "AND (:status IS NULL OR ja.status = :status) " +
           "AND (:jobId IS NULL OR ja.job.id = :jobId) " +
           "ORDER BY ja.appliedAt DESC")
    List<JobApplication> filterRecruiterApplications(
        @Param("recruiterId") Long recruiterId,
        @Param("status") ApplicationStatus status,
        @Param("jobId") Long jobId
    );
}
