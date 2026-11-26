package com.jobportal.dto;

import com.jobportal.model.Role;

public class AuthResponse {
    private boolean success;
    private String message;
    private UserSummary user;

    public AuthResponse() {}

    public AuthResponse(boolean success, String message, UserSummary user) {
        this.success = success;
        this.message = message;
        this.user = user;
    }

    public static class UserSummary {
        private Long id;
        private String email;
        private String fullName;
        private Role role;
        private String companyName;
        private String headline;

        public UserSummary(Long id, String email, String fullName, Role role, String companyName, String headline) {
            this.id = id;
            this.email = email;
            this.fullName = fullName;
            this.role = role;
            this.companyName = companyName;
            this.headline = headline;
        }

        public Long getId() {
            return id;
        }

        public String getEmail() {
            return email;
        }

        public String getFullName() {
            return fullName;
        }

        public Role getRole() {
            return role;
        }

        public String getCompanyName() {
            return companyName;
        }

        public String getHeadline() {
            return headline;
        }
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public UserSummary getUser() {
        return user;
    }

    public void setUser(UserSummary user) {
        this.user = user;
    }
}
