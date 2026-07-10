package com.example.petpulse.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.petpulse.entity.Shelter;
import com.example.petpulse.security.UserDetailsImpl;
import com.example.petpulse.service.ShelterService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/shelters")
public class ShelterController {

    @Autowired
    private ShelterService service;

    /** Resolve the authenticated principal to UserDetailsImpl */
    private UserDetailsImpl principal(Authentication auth) {
        return (UserDetailsImpl) auth.getPrincipal();
    }

    @PostMapping("/save")
    public ResponseEntity<Shelter> create(
            @Valid @RequestBody Shelter shelter,
            Authentication auth) {

        return new ResponseEntity<>(service.save(shelter, principal(auth)), HttpStatus.CREATED);
    }

    @GetMapping("/get")
    public List<Shelter> getAll() {
        return service.getAll();
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Shelter> getShelter(@PathVariable Long id) {
        return ResponseEntity.ok(service.getShelterDetails(id));
    }

    /**
     * Returns the shelter managed by the currently authenticated ROLE_SHELTER user.
     * Used by the frontend at login time to discover the user's own shelter ID.
     */
    @GetMapping("/my-shelter")
    public ResponseEntity<?> getMyShelter(Authentication auth) {
        UserDetailsImpl userDetails = principal(auth);
        return service.getShelterByManagerId(userDetails.getId())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build()); // 204 if not yet assigned
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Shelter> updateShelter(
            @PathVariable Long id,
            @Valid @RequestBody Shelter shelter,
            Authentication auth) {

        Shelter updated = service.updateShelter(id, shelter, principal(auth));
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<Shelter> patchShelter(
            @PathVariable Long id,
            @RequestBody Shelter shelter,
            Authentication auth) {

        Shelter patched = service.patchShelter(id, shelter, principal(auth));
        return ResponseEntity.ok(patched);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteShelter(
            @PathVariable Long id,
            Authentication auth) {

        service.getDelete(id, principal(auth));
        return ResponseEntity.ok("Shelter deleted successfully");
    }
}