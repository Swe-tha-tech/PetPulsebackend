package com.example.petpulse.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.petpulse.entity.User;
import com.example.petpulse.exception.ResourceNotFoundException;
import com.example.petpulse.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ================= CREATE USER =================
    public User saveUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (user.getRole() == null) {
            throw new IllegalArgumentException("Role is required");
        }

        // Encrypt password BEFORE saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    // ================= GET ALL =================
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ================= GET BY ROLE =================
    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role);
    }

    // ================= GET BY ID =================
    public User getUserById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));
    }

    // ================= UPDATE =================
    public User updateUser(Long id, User details) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));

        if (details.getUsername() != null && !details.getUsername().isBlank()) {
            user.setUsername(details.getUsername());
        }

        if (details.getPassword() != null && !details.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(details.getPassword()));
        }

        if (details.getRole() != null) {
            user.setRole(details.getRole());
        }

        if (details.getFullName() != null && !details.getFullName().isBlank()) {
            user.setFullName(details.getFullName());
        }

        if (details.getEmail() != null && !details.getEmail().isBlank()) {
            user.setEmail(details.getEmail());
        }

        if (details.getPhone() != null && !details.getPhone().isBlank()) {
            user.setPhone(details.getPhone());
        }

        return userRepository.save(user);
    }

    // ================= DELETE =================
    public String deleteUser(Long id) {

        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }

        userRepository.deleteById(id);
        return "User deleted successfully!";
    }

    // ================= PATCH =================
    public User patchUser(Long id, User patch) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));

        if (patch.getUsername() != null && !patch.getUsername().isBlank())
            user.setUsername(patch.getUsername());

        if (patch.getEmail() != null && !patch.getEmail().isBlank())
            user.setEmail(patch.getEmail());

        if (patch.getPassword() != null && !patch.getPassword().isBlank())
            user.setPassword(passwordEncoder.encode(patch.getPassword()));

        if (patch.getRole() != null)
            user.setRole(patch.getRole());

        if (patch.getFullName() != null && !patch.getFullName().isBlank())
            user.setFullName(patch.getFullName());

        if (patch.getPhone() != null && !patch.getPhone().isBlank())
            user.setPhone(patch.getPhone());

        return userRepository.save(user);
    }
}