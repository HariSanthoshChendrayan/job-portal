package com.jobportal.service;

import com.jobportal.dto.RegisterRequest;
import com.jobportal.model.Role;
import com.jobportal.model.User;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
            throw new IllegalArgumentException("An account already exists with email: " + request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName().trim());
        user.setRole(request.getRole() != null ? request.getRole() : Role.JOB_SEEKER);
        user.setPhone(request.getPhone());
        user.setCompanyName(request.getCompanyName());
        user.setCompanyWebsite(request.getCompanyWebsite());
        user.setHeadline(request.getHeadline());
        user.setSkills(request.getSkills());
        user.setExperienceYears(request.getExperienceYears() != null ? request.getExperienceYears() : 0);
        user.setEducation(request.getEducation());

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() ||
            "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("No user is currently authenticated.");
        }

        if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database."));
        }

        return userRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalStateException("Authenticated user not found with email: " + authentication.getName()));
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
    }

    @Transactional
    public User updateProfile(User updatedDetails) {
        User current = getCurrentAuthenticatedUser();

        if (updatedDetails.getFullName() != null && !updatedDetails.getFullName().isBlank()) {
            current.setFullName(updatedDetails.getFullName().trim());
        }
        if (updatedDetails.getPhone() != null) {
            current.setPhone(updatedDetails.getPhone());
        }
        if (updatedDetails.getHeadline() != null) {
            current.setHeadline(updatedDetails.getHeadline());
        }
        if (updatedDetails.getSkills() != null) {
            current.setSkills(updatedDetails.getSkills());
        }
        if (updatedDetails.getExperienceYears() != null) {
            current.setExperienceYears(updatedDetails.getExperienceYears());
        }
        if (updatedDetails.getEducation() != null) {
            current.setEducation(updatedDetails.getEducation());
        }
        if (current.getRole() == Role.RECRUITER) {
            if (updatedDetails.getCompanyName() != null) {
                current.setCompanyName(updatedDetails.getCompanyName());
            }
            if (updatedDetails.getCompanyWebsite() != null) {
                current.setCompanyWebsite(updatedDetails.getCompanyWebsite());
            }
        }

        return userRepository.save(current);
    }
}
