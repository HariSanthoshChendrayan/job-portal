package com.jobportal.repository;

import com.jobportal.model.Job;
import com.jobportal.model.JobType;
import com.jobportal.model.WorkplaceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByIsActiveTrueOrderByPostedAtDesc();

    List<Job> findByRecruiterIdOrderByPostedAtDesc(Long recruiterId);

    long countByRecruiterId(Long recruiterId);

    long countByRecruiterIdAndIsActiveTrue(Long recruiterId);

    @Query("SELECT j FROM Job j WHERE j.isActive = true " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "     LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(j.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(j.requirements) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:category IS NULL OR :category = '' OR LOWER(j.category) = LOWER(:category)) " +
           "AND (:location IS NULL OR :location = '' OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "AND (:jobType IS NULL OR j.jobType = :jobType) " +
           "AND (:workplaceType IS NULL OR j.workplaceType = :workplaceType) " +
           "ORDER BY j.postedAt DESC")
    List<Job> searchJobs(
        @Param("keyword") String keyword,
        @Param("category") String category,
        @Param("location") String location,
        @Param("jobType") JobType jobType,
        @Param("workplaceType") WorkplaceType workplaceType
    );

    @Query("SELECT DISTINCT j.category FROM Job j WHERE j.isActive = true ORDER BY j.category")
    List<String> findDistinctCategories();

    @Query("SELECT DISTINCT j.location FROM Job j WHERE j.isActive = true ORDER BY j.location")
    List<String> findDistinctLocations();
}
