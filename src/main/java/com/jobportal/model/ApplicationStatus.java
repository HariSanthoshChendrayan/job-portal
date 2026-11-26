package com.jobportal.model;

public enum ApplicationStatus {
    APPLIED("Applied", "badge-primary"),
    UNDER_REVIEW("Under Review", "badge-warning"),
    SHORTLISTED("Shortlisted", "badge-info"),
    INTERVIEWING("Interviewing", "badge-purple"),
    OFFERED("Offered", "badge-success"),
    REJECTED("Rejected", "badge-danger"),
    WITHDRAWN("Withdrawn", "badge-secondary");

    private final String displayName;
    private final String badgeClass;

    ApplicationStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
