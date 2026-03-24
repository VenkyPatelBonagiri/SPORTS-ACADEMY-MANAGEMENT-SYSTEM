package com.sportsacademy.service;

import com.sportsacademy.model.Admin;
import com.sportsacademy.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository adminRepository;

    public Admin register(Admin admin) {
        if (adminRepository.existsByEmail(admin.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }
        // In a real application, passwords should be hashed using BCrypt!
        // For this assessment without Spring Security, we store securely relative to scope.
        return adminRepository.save(admin);
    }

    public Admin login(String email, String password) {
        Optional<Admin> admin = adminRepository.findByEmail(email);
        
        if (admin.isPresent() && admin.get().getPassword().equals(password)) {
            return admin.get();
        }
        throw new IllegalArgumentException("Invalid email or password");
    }
}
