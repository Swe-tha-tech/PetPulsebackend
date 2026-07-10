package com.example.petpulse.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.petpulse.entity.Shelter;
import com.example.petpulse.entity.User;
import com.example.petpulse.repository.AdoptionRequestRepository;
import com.example.petpulse.repository.AppointmentRepository;
import com.example.petpulse.repository.MedicalRecordRepository;
import com.example.petpulse.repository.PetRepository;
import com.example.petpulse.repository.ShelterRepository;
import com.example.petpulse.repository.UserRepository;
import com.example.petpulse.repository.VaccinationRepository;
import com.example.petpulse.service.ActivityService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PetRepository petRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private AdoptionRequestRepository adoptionRequestRepository;
    @Autowired
    private VaccinationRepository vaccinationRepository;
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;
    @Autowired
    private ShelterRepository shelterRepository;
    @Autowired
    private ActivityService activityService;

    private User getAuthenticatedUser(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByUsername(principal.getName()).orElse(null);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats(Principal principal) {
        User user = getAuthenticatedUser(principal);
        if (user == null) return ResponseEntity.status(401).build();

        Map<String, Object> stats = new HashMap<>();
        String role = user.getRole().name();

        if ("ROLE_ADMIN".equals(role)) {
            stats.put("totalUsers", userRepository.count());
            stats.put("registeredPets", petRepository.count());
            stats.put("appointments", appointmentRepository.count());
            stats.put("pendingAdoptions", adoptionRequestRepository.count());
        } else if ("ROLE_OWNER".equals(role)) {
            stats.put("myPets", petRepository.findByOwnerId(user.getId()).size());
            stats.put("upcomingAppointments", appointmentRepository.findByPet_OwnerId(user.getId()).size());
            stats.put("vaccinationsDue", vaccinationRepository.findByPet_OwnerId(user.getId()).size());
            stats.put("myAdoptionRequests", adoptionRequestRepository.findByApplicantId(user.getId()).size());
        } else if ("ROLE_VET".equals(role)) {
            long todaysAppointments = appointmentRepository.findByVeterinarianId(user.getId()).stream()
                    .filter(a -> a.getAppointmentDate() != null && a.getAppointmentDate().toLocalDate().equals(LocalDate.now()))
                    .count();
            long pendingMedicalRecords = medicalRecordRepository.findByVeterinarianId(user.getId()).stream()
                    .filter(m -> "PENDING".equalsIgnoreCase(m.getStatus()) || "ACTIVE".equalsIgnoreCase(m.getStatus()))
                    .count();
            long completedTreatments = medicalRecordRepository.findByVeterinarianId(user.getId()).stream()
                    .filter(m -> "COMPLETED".equalsIgnoreCase(m.getStatus()))
                    .count();
            long assignedPets = appointmentRepository.findByVeterinarianId(user.getId()).stream()
                    .map(a -> a.getPet() != null ? a.getPet().getId() : null)
                    .filter(java.util.Objects::nonNull)
                    .distinct()
                    .count();
            stats.put("todaysAppointments", todaysAppointments);
            stats.put("pendingMedicalRecords", pendingMedicalRecords);
            stats.put("completedTreatments", completedTreatments);
            stats.put("assignedPets", assignedPets);
        } else if ("ROLE_SHELTER".equals(role)) {
            Shelter shelter = shelterRepository.findByManagedById(user.getId()).orElse(null);
            if (shelter != null) {
                stats.put("shelterPets", petRepository.findByShelterId(shelter.getId()).size());
                long pendingRequests = adoptionRequestRepository.findByPet_ShelterId(shelter.getId()).stream()
                        .filter(r -> "PENDING".equalsIgnoreCase(r.getStatus()))
                        .count();
                long monthlyAdoptions = adoptionRequestRepository.findByPet_ShelterId(shelter.getId()).stream()
                        .filter(r -> "APPROVED".equalsIgnoreCase(r.getStatus()) && r.getRequestDate() != null && r.getRequestDate().getMonth() == LocalDate.now().getMonth())
                        .count();
                stats.put("pendingAdoptions", pendingRequests);
                stats.put("shelterCapacity", shelter.getCapacity());
                stats.put("monthlyAdoptions", monthlyAdoptions);
            } else {
                stats.put("shelterPets", 0);
                stats.put("pendingAdoptions", 0);
                stats.put("shelterCapacity", 0);
                stats.put("monthlyAdoptions", 0);
            }
        }

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/activities")
    public ResponseEntity<?> getActivities(Principal principal) {
        User user = getAuthenticatedUser(principal);
        if (user == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(activityService.getRecentActivities(user));
    }
}
