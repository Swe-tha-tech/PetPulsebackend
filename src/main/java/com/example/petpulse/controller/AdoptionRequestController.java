package com.example.petpulse.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import com.example.petpulse.entity.AdoptionRequest;
import com.example.petpulse.entity.Shelter;
import com.example.petpulse.entity.User;
import com.example.petpulse.repository.AdoptionRequestRepository;
import com.example.petpulse.repository.ShelterRepository;
import com.example.petpulse.repository.UserRepository;
import com.example.petpulse.service.ActivityService;
import com.example.petpulse.service.AdoptionRequestService;
import com.example.petpulse.service.NotificationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/adoptionrequests")
public class AdoptionRequestController {

    @Autowired
    private AdoptionRequestService service;

    @Autowired
    private AdoptionRequestRepository adoptionRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private NotificationService notificationService;

    private User getAuthenticatedUser(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByUsername(principal.getName()).orElse(null);
    }

    @PostMapping("/save")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<AdoptionRequest> create(
            @Valid @RequestBody AdoptionRequest request, Principal principal) {

        User user = getAuthenticatedUser(principal);
        if (user != null && "ROLE_OWNER".equals(user.getRole().name())) {
            request.setApplicant(user);
        }

        AdoptionRequest saved = service.save(request);

        if (user != null) {
            activityService.logActivity(user.getUsername() + " submitted an adoption request for " + (saved.getPet() != null ? saved.getPet().getPetName() : "a pet"), "ALL");
        }
        
        String petName = saved.getPet() != null ? saved.getPet().getPetName() : "a pet";
        List<User> admins = userRepository.findByRole(User.Role.ROLE_ADMIN);
        for (User admin : admins) {
            notificationService.sendNotification(admin, "New adoption request received for " + petName, "INFO");
        }
        
        if (saved.getPet() != null && saved.getPet().getShelter() != null && saved.getPet().getShelter().getManagedBy() != null) {
            notificationService.sendNotification(saved.getPet().getShelter().getManagedBy(), "New adoption request received for " + petName, "INFO");
        }

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/get")
    public List<AdoptionRequest> getAll(Principal principal) {
        User user = getAuthenticatedUser(principal);
        if (user == null) return service.getAll();

        if ("ROLE_OWNER".equals(user.getRole().name())) {
            return adoptionRequestRepository.findByApplicantId(user.getId());
        } else if ("ROLE_SHELTER".equals(user.getRole().name())) {
            Shelter shelter = shelterRepository.findByManagedById(user.getId()).orElse(null);
            if (shelter != null) {
                return adoptionRequestRepository.findByPet_ShelterId(shelter.getId());
            }
            return List.of();
        }
        return service.getAll();
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<AdoptionRequest> getRequest(@PathVariable Long id) {
        return ResponseEntity.ok(service.getRequestDetails(id));
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('SHELTER') or hasRole('ADMIN')")
    public ResponseEntity<AdoptionRequest> updateRequest(
            @PathVariable Long id,
            @Valid @RequestBody AdoptionRequest request, Principal principal) {

        AdoptionRequest updated = service.updateRequest(id, request);
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            activityService.logActivity(user.getUsername() + " updated an adoption request to " + updated.getStatus(), "ALL");
            if (updated.getApplicant() != null) {
                notificationService.sendNotification(updated.getApplicant(), "Your adoption request status was updated to " + updated.getStatus(), "INFO");
            }
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AdoptionRequest> patchRequest(
            @PathVariable Long id,
            @RequestBody AdoptionRequest request) {
        return ResponseEntity.ok(service.patchRequest(id, request));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteRequest(@PathVariable Long id, Principal principal) {
        service.deleteRequest(id);
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            activityService.logActivity(user.getUsername() + " deleted an adoption request", "ALL");
        }
        return ResponseEntity.ok("Request deleted successfully");
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }
}
