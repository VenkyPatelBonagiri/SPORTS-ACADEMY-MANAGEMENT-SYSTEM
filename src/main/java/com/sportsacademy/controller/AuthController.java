package com.sportsacademy.controller;

import com.sportsacademy.model.Admin;
import com.sportsacademy.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allow requests from our frontend
public class AuthController {

    private final AdminService adminService;

    @PostMapping("/register")
    public ResponseEntity<Admin> register(@Valid @RequestBody Admin admin) {
        return new ResponseEntity<>(adminService.register(admin), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        if (email == null || password == null) {
            throw new IllegalArgumentException("Email and password are required");
        }

        Admin loggedInAdmin = adminService.login(email, password);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("adminId", loggedInAdmin.getId());
        response.put("name", loggedInAdmin.getName());
        response.put("email", loggedInAdmin.getEmail());
        
        return ResponseEntity.ok(response);
    }
}
