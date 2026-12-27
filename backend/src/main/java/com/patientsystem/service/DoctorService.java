package com.patientsystem.service;

import com.patientsystem.dto.DoctorCreateRequest;
import com.patientsystem.dto.DoctorResponse;
import com.patientsystem.dto.DoctorUpdateRequest;
import com.patientsystem.entity.Doctor;
import com.patientsystem.entity.Role;
import com.patientsystem.entity.User;
import com.patientsystem.entity.UserStatus;
import com.patientsystem.exception.ConflictException;
import com.patientsystem.exception.ResourceNotFoundException;
import com.patientsystem.repository.DoctorRepository;
import com.patientsystem.repository.UserRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(DoctorRepository doctorRepository,
                         UserRepository userRepository,
                         PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates the DOCTOR login and the doctor profile in ONE transaction:
     * if either insert fails, neither is saved.
     */
    @Transactional
    public DoctorResponse create(DoctorCreateRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username already exists: " + username);
        }

        String name = normalizeName(request.doctorName());

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(name);
        user.setRole(Role.DOCTOR);
        user.setStatus(UserStatus.ACTIVE);
        user = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        applyProfile(doctor, name, request.specialization(), request.contact(), request.email());

        return DoctorResponse.from(doctorRepository.save(doctor));
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> list() {
        return doctorRepository.findAllByOrderByDoctorIdAsc().stream()
                .map(DoctorResponse::from)
                .toList();
    }

    /** Updates the profile and keeps the login's display name (users.full_name) in sync. */
    @Transactional
    public DoctorResponse update(Long id, DoctorUpdateRequest request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + id));

        String name = normalizeName(request.doctorName());
        applyProfile(doctor, name, request.specialization(), request.contact(), request.email());

        User user = doctor.getUser();
        user.setFullName(name);
        userRepository.save(user);

        return DoctorResponse.from(doctorRepository.save(doctor));
    }

    // ------------------------------------------------------------------ helpers

    private void applyProfile(Doctor doctor, String name, String specialization, String contact, String email) {
        doctor.setDoctorName(name);
        doctor.setSpecialization(specialization.trim());
        doctor.setContact(blankToNull(contact));
        doctor.setEmail(blankToNull(email));
    }

    private String normalizeName(String name) {
        return name.trim().replaceAll("\\s+", " ");
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}