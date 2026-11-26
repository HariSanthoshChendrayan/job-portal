package com.jobportal.model;

public enum WorkplaceType {
    ON_SITE("On-site"),
    REMOTE("Remote"),
    HYBRID("Hybrid");

    private final String displayName;

    WorkplaceType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
