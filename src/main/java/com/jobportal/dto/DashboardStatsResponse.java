package com.jobportal.dto;

import java.util.Map;

public class DashboardStatsResponse {
    private long totalJobs;
    private long activeJobs;
    private long totalApplications;
    private long shortlistedCount;
    private long interviewingCount;
    private long offeredCount;
    private Map<String, Long> statusBreakdown;

    public DashboardStatsResponse() {}

    public long getTotalJobs() {
        return totalJobs;
    }

    public void setTotalJobs(long totalJobs) {
        this.totalJobs = totalJobs;
    }

    public long getActiveJobs() {
        return activeJobs;
    }

    public void setActiveJobs(long activeJobs) {
        this.activeJobs = activeJobs;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public long getShortlistedCount() {
        return shortlistedCount;
    }

    public void setShortlistedCount(long shortlistedCount) {
        this.shortlistedCount = shortlistedCount;
    }

    public long getInterviewingCount() {
        return interviewingCount;
    }

    public void setInterviewingCount(long interviewingCount) {
        this.interviewingCount = interviewingCount;
    }

    public long getOfferedCount() {
        return offeredCount;
    }

    public void setOfferedCount(long offeredCount) {
        this.offeredCount = offeredCount;
    }

    public Map<String, Long> getStatusBreakdown() {
        return statusBreakdown;
    }

    public void setStatusBreakdown(Map<String, Long> statusBreakdown) {
        this.statusBreakdown = statusBreakdown;
    }
}
