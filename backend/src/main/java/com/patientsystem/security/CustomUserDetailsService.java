package com.patientsystem.security;

import com.patientsystem.entity.User;
import com.patientsystem.entity.UserStatus;
import com.patientsystem.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Loads a user from MySQL for Spring Security.
 * INACTIVE users are returned as "disabled", so they cannot log in
 * and an old token stops working as soon as the account is deactivated.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())      // becomes ROLE_ADMIN, ROLE_DOCTOR, ...
                .disabled(user.getStatus() != UserStatus.ACTIVE)
                .build();
    }
}