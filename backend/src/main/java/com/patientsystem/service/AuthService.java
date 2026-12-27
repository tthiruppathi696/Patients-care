package com.patientsystem.service;

import com.patientsystem.dto.ChangePasswordRequest;
import com.patientsystem.dto.LoginRequest;
import com.patientsystem.dto.LoginResponse;
import com.patientsystem.entity.User;
import com.patientsystem.exception.BadRequestException;
import com.patientsystem.exception.ResourceNotFoundException;
import com.patientsystem.repository.UserRepository;
import com.patientsystem.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Checks the username and password. Wrong credentials and inactive accounts
     * both throw an AuthenticationException, which becomes a 401 "Invalid credentials".
     */
    public LoginResponse login(LoginRequest request) {
        String username = request.username().trim();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, request.password()));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        String token = jwtService.generateToken(user);
        return new LoginResponse(token, user.getRole(), user.getUserId(), user.getFullName());
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (request.oldPassword().equals(request.newPassword())) {
            throw new BadRequestException("New password must be different from the current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }
}