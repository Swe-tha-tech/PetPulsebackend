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

import com.example.petpulse.entity.Appointment;
import com.example.petpulse.entity.User;
import com.example.petpulse.repository.AppointmentRepository;
import com.example.petpulse.repository.PetRepository;
import com.example.petpulse.repository.UserRepository;
import com.example.petpulse.entity.Pet;
import com.example.petpulse.service.ActivityService;
import com.example.petpulse.service.AppointmentService;
import com.example.petpulse.service.NotificationService;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService service;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private NotificationService notificationService;

    private User getAuthenticatedUser(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByUsername(principal.getName()).orElse(null);
    }

    @PostMapping("/save")
    @PreAuthorize("hasRole('OWNER') or hasRole('ADMIN')")
    public ResponseEntity<Appointment> create(
            @Valid @RequestBody Appointment appointment, Principal principal) {

        User user = getAuthenticatedUser(principal);
        if (user != null && "ROLE_OWNER".equals(user.getRole().name())) {
            Pet pet = petRepository.findById(appointment.getPet().getId()).orElse(null);
            if (pet == null || pet.getOwner() == null || !pet.getOwner().getId().equals(user.getId())) {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
        }

        Appointment saved = service.save(appointment);
        
        if (user != null) {
            activityService.logActivity(user.getUsername() + " booked a new appointment", "ALL");
            
            // Notify Veterinarian
            if (saved.getVeterinarian() != null) {
                notificationService.sendNotification(saved.getVeterinarian(), "New appointment booked for " + saved.getAppointmentDate(), "INFO");
            }
            // Notify Owner
            if (saved.getPet() != null && saved.getPet().getOwner() != null && !saved.getPet().getOwner().getId().equals(user.getId())) {
                notificationService.sendNotification(saved.getPet().getOwner(), "Your pet has a new appointment on " + saved.getAppointmentDate(), "INFO");
            }
        }

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/get")
    public List<Appointment> getAll(Principal principal) {
        User user = getAuthenticatedUser(principal);
        if (user == null) return service.getAll();

        if ("ROLE_OWNER".equals(user.getRole().name())) {
            return appointmentRepository.findByPet_OwnerId(user.getId());
        } else if ("ROLE_VET".equals(user.getRole().name())) {
            return appointmentRepository.findByVeterinarianId(user.getId());
        }
        return service.getAll();
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Appointment> getAppointment(@PathVariable Long id) {
        Appointment appointment = service.getAppointmentDetails(id);
        return ResponseEntity.ok(appointment);
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('VET') or hasRole('ADMIN')")
    public ResponseEntity<Appointment> updateAppointment(
            @PathVariable Long id,
            @Valid @RequestBody Appointment appointment, Principal principal) {

        Appointment updated = service.updateAppointment(id, appointment);
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            activityService.logActivity(user.getUsername() + " updated an appointment", "ALL");
        }
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Appointment> patchAppointment(
            @PathVariable Long id,
            @RequestBody Appointment appointment) {
        Appointment patched = service.patchAppointment(id, appointment);
        return ResponseEntity.ok(patched);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteAppointment(
            @PathVariable Long id, Principal principal) {
        service.getDelete(id);
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            activityService.logActivity(user.getUsername() + " canceled an appointment", "ALL");
        }
        return ResponseEntity.ok("Appointment deleted successfully");
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }
}