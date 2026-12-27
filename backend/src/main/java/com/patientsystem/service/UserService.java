package com.patientsystem.service;

import com.patientsystem.dto.CreateUserRequest;
import com.patientsystem.dto.UserResponse;
import com.patientsystem.entity.Role;
import com.patientsystem.entity.User;
import com.patientsystem.entity.UserStatus;
import com.patientsystem.exception.BadRequestException;
import com.patientsystem.exception.ConflictException;
import com.patientsystem.exception.ResourceNotFoundException;
import com.patientsystem.repository.UserRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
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

    /** Creates an ADMIN or RECEPTIONIST account. Doctor accounts are created with the doctor profile (Phase 4). */
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (request.role() == Role.DOCTOR) {
            throw new BadRequestException(
                    "Doctor accounts are created together with the doctor profile (POST /api/doctors)");
        }

        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username already exists: " + username);
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(request.role());
        user.setStatus(UserStatus.ACTIVE);

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll(Sort.by("userId")).stream()
                .map(UserResponse::from)
                .toList();
    }

    /** Activates or deactivates an account. An admin cannot deactivate their own account. */
    @Transactional
    public UserResponse updateStatus(Long id, UserStatus newStatus, String currentUsername) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));

        if (user.getUsername().equals(currentUsername) && newStatus == UserStatus.INACTIVE) {
            throw new BadRequestException("You cannot deactivate your own account");
        }

        user.setStatus(newStatus);
        return UserResponse.from(userRepository.save(user));
    }
}