package com.example.petpulse.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import com.example.petpulse.entity.MedicalRecord;
import com.example.petpulse.entity.User;
import com.example.petpulse.repository.MedicalRecordRepository;
import com.example.petpulse.repository.UserRepository;
import com.example.petpulse.service.ActivityService;
import com.example.petpulse.service.MedicalRecordService;
import com.example.petpulse.service.NotificationService;

@RestController
@RequestMapping("/medicalrecords")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService service;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private NotificationService notificationService;

    private User getAuthenticatedUser(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByUsername(principal.getName()).orElse(null);
    }

    @PostMapping("/save")
    @PreAuthorize("hasRole('VET') or hasRole('ADMIN')")
    public ResponseEntity<MedicalRecord> create(
            @Valid @RequestBody MedicalRecord record, Principal principal) {

        User user = getAuthenticatedUser(principal);
        if (user != null && "ROLE_VET".equals(user.getRole().name())) {
            record.setVeterinarian(user);
        }

        MedicalRecord saved = service.save(record);

        if (user != null) {
            activityService.logActivity(user.getUsername() + " created a medical record for " + (saved.getPet() != null ? saved.getPet().getPetName() : "a pet"), "ALL");
        }
        
        if (saved.getPet() != null && saved.getPet().getOwner() != null) {
            notificationService.sendNotification(saved.getPet().getOwner(), "A new medical record has been added for your pet " + saved.getPet().getPetName(), "SUCCESS");
        }

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/get")
    public List<MedicalRecord> getAll(Principal principal) {
        User user = getAuthenticatedUser(principal);
        if (user == null) return service.getAll();

        if ("ROLE_OWNER".equals(user.getRole().name())) {
            return medicalRecordRepository.findByPet_OwnerId(user.getId());
        } else if ("ROLE_VET".equals(user.getRole().name())) {
            return medicalRecordRepository.findByVeterinarianId(user.getId());
        }
        return service.getAll();
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<MedicalRecord> getMedicalRecord(@PathVariable Long id) {
        return ResponseEntity.ok(service.getMedicalRecordDetails(id));
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('VET') or hasRole('ADMIN')")
    public ResponseEntity<MedicalRecord> updateMedicalRecord(
            @PathVariable Long id,
            @Valid @RequestBody MedicalRecord record, Principal principal) {

        MedicalRecord updated = service.updateMedicalRecord(id, record);
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            activityService.logActivity(user.getUsername() + " updated a medical record", "ALL");
            if (updated.getPet() != null && updated.getPet().getOwner() != null) {
                notificationService.sendNotification(updated.getPet().getOwner(), "Medical record updated for your pet " + updated.getPet().getPetName(), "INFO");
            }
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MedicalRecord> patchMedicalRecord(
            @PathVariable Long id,
            @RequestBody MedicalRecord record) {
        return ResponseEntity.ok(service.patchMedicalRecord(id, record));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteMedicalRecord(
            @PathVariable Long id, Principal principal) {
        service.getDelete(id);
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            activityService.logActivity(user.getUsername() + " deleted a medical record", "ALL");
        }
        return ResponseEntity.ok("Medical Record deleted successfully");
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }
}