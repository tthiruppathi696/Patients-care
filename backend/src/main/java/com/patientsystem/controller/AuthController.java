package com.patientsystem.controller;

import com.patientsystem.dto.ChangePasswordRequest;
import com.patientsystem.dto.LoginRequest;
import com.patientsystem.dto.LoginResponse;
import com.patientsystem.service.AuthService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Public endpoint: returns the JWT token, role, user id and full name. */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** Any logged-in user can change their own password. */
    @PutMapping("/change-password")
    public Map<String, String> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                              Authentication authentication) {
        authService.changePassword(authentication.getName(), request);
        return Map.of("message", "Password changed successfully");
    }
}