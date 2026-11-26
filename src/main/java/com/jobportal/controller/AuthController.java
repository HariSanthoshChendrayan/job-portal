package com.jobportal.controller;

import com.jobportal.dto.ApiResponse;
import com.jobportal.dto.AuthResponse;
import com.jobportal.dto.LoginRequest;
import com.jobportal.dto.RegisterRequest;
import com.jobportal.model.User;
import com.jobportal.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse.UserSummary>> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.registerUser(request);
        AuthResponse.UserSummary summary = new AuthResponse.UserSummary(
            user.getId(),
            user.getEmail(),
            user.getFullName(),
            user.getRole(),
            user.getCompanyName(),
            user.getHeadline()
        );
        return ResponseEntity.ok(ApiResponse.success("Account created successfully! You can now log in.", summary));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse.UserSummary>> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletRequest httpRequest,
        HttpServletResponse httpResponse
    ) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail().trim().toLowerCase(), request.getPassword())
        );

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);

        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext);

        User user = userService.getCurrentAuthenticatedUser();
        AuthResponse.UserSummary summary = new AuthResponse.UserSummary(
            user.getId(),
            user.getEmail(),
            user.getFullName(),
            user.getRole(),
            user.getCompanyName(),
            user.getHeadline()
        );

        return ResponseEntity.ok(ApiResponse.success("Login successful!", summary));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getCurrentUser() {
        try {
            User user = userService.getCurrentAuthenticatedUser();
            return ResponseEntity.ok(ApiResponse.success("User fetched successfully", user));
        } catch (Exception ex) {
            return ResponseEntity.status(401).body(ApiResponse.error("Not authenticated"));
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<User>> updateProfile(@RequestBody User userDetails) {
        User updated = userService.updateProfile(userDetails);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
    }
}
