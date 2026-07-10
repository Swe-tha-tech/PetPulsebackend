package com.example.petpulse.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.petpulse.entity.SystemUser;
import com.example.petpulse.repository.SystemUserRepo;
import com.example.petpulse.service.AuthService;
import com.example.petpulse.service.JwtService;


@RestController
public class SystemAuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthService authService;

    @Autowired
    private SystemUserRepo systemUserRepo;

    // REGISTER API
    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody SystemUser user) {
        try {
            SystemUser saved = authService.register(user);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();

            // Handle duplicate email case
            if (e.getMessage() != null &&
                e.getMessage().toLowerCase().contains("duplicate")) {

                error.put("message", "Email is already registered. Please use a different email.");
            } else {
                error.put("message", "Registration failed: " + e.getMessage());
            }

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    // LOGIN API
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody SystemUser user) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    user.getEmail(),
                    user.getPassword()
                )
            );

            String token = jwtService.generateToken(user.getEmail());

            SystemUser systemUser = systemUserRepo.findByEmail(user.getEmail()).orElse(null);
            String role = (systemUser != null && systemUser.getRole() != null) ? systemUser.getRole().name() : "";

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Login Successful");
            response.put("token", token);
            response.put("role", role);

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Invalid Email or Password");

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(response);
        }
    }
}
