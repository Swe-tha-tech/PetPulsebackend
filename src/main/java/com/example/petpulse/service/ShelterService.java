package com.example.petpulse.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.example.petpulse.entity.Shelter;
import com.example.petpulse.entity.User;
import com.example.petpulse.exception.ResourceNotFoundException;
import com.example.petpulse.repository.ShelterRepository;
import com.example.petpulse.repository.UserRepository;
import com.example.petpulse.security.UserDetailsImpl;


@Service
public class ShelterService {

    private final ShelterRepository repository;
    private final UserRepository userRepository;

    public ShelterService(ShelterRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    // ──────────────────────────────────────────
    // Helper: resolve the principal to a User entity (if ROLE_SHELTER)
    // ──────────────────────────────────────────
    private boolean isShelterRole(UserDetailsImpl principal) {
        return principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SHELTER"));
    }

    /**
     * Ownership guard for update/delete.
     * Throws AccessDeniedException (→ HTTP 403) if the caller is ROLE_SHELTER
     * but does NOT manage the requested shelter.
     */
    private void assertOwnership(Long shelterId, UserDetailsImpl principal) {
        if (!isShelterRole(principal)) return; // Admins bypass

        Shelter shelter = repository.findById(shelterId)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found with id: " + shelterId));

        if (shelter.getManagedBy() == null
                || !shelter.getManagedBy().getId().equals(principal.getId())) {
            throw new AccessDeniedException(
                    "You do not have permission to modify this shelter.");
        }
    }

    // ──────────────────────────────────────────
    // CREATE
    // ──────────────────────────────────────────
    public Shelter save(Shelter shelter, UserDetailsImpl principal) {

        if (shelter == null) throw new IllegalArgumentException("Shelter cannot be null");
        if (shelter.getShelterName() == null || shelter.getShelterName().isBlank())
            throw new IllegalArgumentException("Shelter name is required");
        if (shelter.getLocation() == null || shelter.getLocation().isBlank())
            throw new IllegalArgumentException("Location is required");
        if (shelter.getCapacity() == null || shelter.getCapacity() <= 0)
            throw new IllegalArgumentException("Capacity must be greater than 0");

        // Auto-assign this shelter to the ROLE_SHELTER user who creates it
        if (isShelterRole(principal)) {
            User manager = userRepository.findById(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            shelter.setManagedBy(manager);
        }

        return repository.save(shelter);
    }

    // ──────────────────────────────────────────
    // GET ALL
    // ──────────────────────────────────────────
    public List<Shelter> getAll() {
        return repository.findAll();
    }

    // ──────────────────────────────────────────
    // GET BY ID
    // ──────────────────────────────────────────
    public Shelter getShelterDetails(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid shelter ID");
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found with id: " + id));
    }

    // ──────────────────────────────────────────
    // GET BY MANAGER USER ID  (used at login for ROLE_SHELTER)
    // ──────────────────────────────────────────
    public Optional<Shelter> getShelterByManagerId(Long userId) {
        return repository.findByManagedById(userId);
    }

    // ──────────────────────────────────────────
    // UPDATE (full)
    // ──────────────────────────────────────────
    public Shelter updateShelter(Long id, Shelter data, UserDetailsImpl principal) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid shelter ID");
        if (data == null) throw new IllegalArgumentException("Shelter data cannot be null");

        // 403 if shelter manager tries to touch a shelter they don't own
        assertOwnership(id, principal);

        Shelter existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found with id: " + id));

        if (data.getShelterName() != null && !data.getShelterName().isBlank())
            existing.setShelterName(data.getShelterName());
        if (data.getLocation() != null && !data.getLocation().isBlank())
            existing.setLocation(data.getLocation());
        if (data.getCapacity() != null && data.getCapacity() > 0)
            existing.setCapacity(data.getCapacity());

        // Preserve existing manager assignment — do not overwrite from request body
        return repository.save(existing);
    }

    // ──────────────────────────────────────────
    // PATCH (partial)
    // ──────────────────────────────────────────
    public Shelter patchShelter(Long id, Shelter data, UserDetailsImpl principal) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid shelter ID");
        if (data == null) throw new IllegalArgumentException("Shelter data cannot be null");

        assertOwnership(id, principal);

        Shelter existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found with id: " + id));

        if (data.getShelterName() != null && !data.getShelterName().isBlank())
            existing.setShelterName(data.getShelterName());
        if (data.getLocation() != null && !data.getLocation().isBlank())
            existing.setLocation(data.getLocation());
        if (data.getCapacity() != null && data.getCapacity() > 0)
            existing.setCapacity(data.getCapacity());

        return repository.save(existing);
    }

    // ──────────────────────────────────────────
    // DELETE
    // ──────────────────────────────────────────
    public Shelter getDelete(Long id, UserDetailsImpl principal) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid shelter ID");

        assertOwnership(id, principal);

        Shelter deleteData = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found with id: " + id));

        repository.delete(deleteData);
        return deleteData;
    }
}