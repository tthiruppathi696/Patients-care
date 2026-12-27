package com.patientsystem.dto;

import com.patientsystem.entity.Role;

public record LoginResponse(String token, Role role, Long userId, String fullName) {
}