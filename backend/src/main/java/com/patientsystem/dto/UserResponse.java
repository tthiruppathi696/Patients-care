package com.patientsystem.dto;

import com.patientsystem.entity.Role;
import com.patientsystem.entity.User;
import com.patientsystem.entity.UserStatus;
import java.time.LocalDateTime;

/** What the API returns about a user. It never contains the password hash. */
public record UserResponse(Long userId, String username, String fullName,
                           Role role, UserStatus status, LocalDateTime createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getUserId(), user.getUsername(), user.getFullName(),
                user.getRole(), user.getStatus(), user.getCreatedAt());
    }
}