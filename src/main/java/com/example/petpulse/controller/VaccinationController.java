package com.example.petpulse.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import com.example.petpulse.entity.User;
import com.example.petpulse.entity.Vaccination;
import com.example.petpulse.repository.AppointmentRepository;
import com.example.petpulse.repository.UserRepository;
import com.example.petpulse.repository.VaccinationRepository;
import com.example.petpulse.service.ActivityService;
import com.example.petpulse.service.NotificationService;
import com.example.petpulse.service.VaccinationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/vaccinations")
public class VaccinationController {

    @Autowired
    private VaccinationService vaccinationService;

    @Autowired
    private VaccinationRepository vaccinationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private NotificationService notificationService;

    private User getAuthenticatedUser(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByUsername(principal.getName()).orElse(null);
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER') or hasRole('VET') or hasRole('ADMIN')")
    public ResponseEntity<Vaccination> save(
            @Valid @RequestBody Vaccination vaccination, Principal principal) {

        Vaccination saved = vaccinationService.save(vaccination);
        User user = getAuthenticatedUser(principal);
        
        if (user != null) {
            activityService.logActivity(user.getUsername() + " logged a vaccination for " + (saved.getPet() != null ? saved.getPet().getPetName() : "a pet"), "ALL");
        }

        if (saved.getPet() != null && saved.getPet().getOwner() != null) {
            notificationService.sendNotification(saved.getPet().getOwner(), "Your pet " + saved.getPet().getPetName() + " received a " + saved.getVaccineName() + " vaccination.", "SUCCESS");
        }

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public List<Vaccination> getAll(Principal principal) {
        User user = getAuthenticatedUser(principal);
        if (user == null) return vaccinationService.getAll();

        if ("ROLE_OWNER".equals(user.getRole().name())) {
            return vaccinationRepository.findByPet_OwnerId(user.getId());
        } else if ("ROLE_VET".equals(user.getRole().name())) {
            java.util.Set<Long> assignedPetIds = appointmentRepository.findByVeterinarianId(user.getId()).stream()
                    .map(a -> a.getPet() != null ? a.getPet().getId() : null)
                    .filter(java.util.Objects::nonNull)
                    .collect(java.util.stream.Collectors.toSet());
            return vaccinationService.getAll().stream()
                    .filter(v -> v.getPet() != null && assignedPetIds.contains(v.getPet().getId()))
                    .toList();
        }
        return vaccinationService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vaccination> getVaccination(@PathVariable Long id) {
        Vaccination vaccination = vaccinationService.getVaccinationById(id);
        return ResponseEntity.ok(vaccination);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('VET') or hasRole('ADMIN')")
    public ResponseEntity<Vaccination> updateVaccination(
            @PathVariable Long id,
            @Valid @RequestBody Vaccination vaccination, Principal principal) {

        Vaccination updated = vaccinationService.updateVaccination(id, vaccination);
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            activityService.logActivity(user.getUsername() + " updated a vaccination record", "ALL");
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Vaccination> patchVaccination(
            @PathVariable Long id,
            @RequestBody Vaccination vaccination) {
        return ResponseEntity.ok(vaccinationService.patchVaccination(id, vaccination));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteVaccination(@PathVariable Long id, Principal principal) {
        vaccinationService.deleteVaccination(id);
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            activityService.logActivity(user.getUsername() + " deleted a vaccination record", "ALL");
        }
        return ResponseEntity.ok("Vaccination deleted successfully");
    }

    @GetMapping("/crsf")
    public CsrfToken crsf(CsrfToken token) {
        return token;
    }
}