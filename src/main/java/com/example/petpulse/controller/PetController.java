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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.petpulse.entity.Pet;
import com.example.petpulse.entity.Shelter;
import com.example.petpulse.entity.User;
import com.example.petpulse.repository.AppointmentRepository;
import com.example.petpulse.repository.PetRepository;
import com.example.petpulse.repository.ShelterRepository;
import com.example.petpulse.repository.UserRepository;
import com.example.petpulse.service.ActivityService;
import com.example.petpulse.service.PetService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/pet")
public class PetController {

    @Autowired
    private PetService petService;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private ActivityService activityService;

    private User getAuthenticatedUser(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByUsername(principal.getName()).orElse(null);
    }

    // GET ALL
    @GetMapping
    public List<Pet> getAll(Principal principal) {
        User user = getAuthenticatedUser(principal);
        if (user == null) return petService.getAllPets();

        if ("ROLE_OWNER".equals(user.getRole().name())) {
            return petRepository.findByOwnerId(user.getId());
        } else if ("ROLE_SHELTER".equals(user.getRole().name())) {
            Shelter shelter = shelterRepository.findByManagedById(user.getId()).orElse(null);
            if (shelter != null) {
                return petRepository.findByShelterId(shelter.getId());
            }
            return List.of();
        } else if ("ROLE_VET".equals(user.getRole().name())) {
            return appointmentRepository.findByVeterinarianId(user.getId()).stream()
                    .map(com.example.petpulse.entity.Appointment::getPet)
                    .filter(java.util.Objects::nonNull)
                    .distinct()
                    .toList();
        }
        return petService.getAllPets();
    }

    // GET AVAILABLE
    @GetMapping("/available")
    public List<Pet> getAvailablePets(Principal principal) {
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            return petRepository.findAdoptablePetsExcludingOwner(user.getId());
        }
        return petRepository.findByAvailableForAdoptionTrue();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Pet> getById(@PathVariable Long id) {
        return ResponseEntity.ok(petService.findById(id));
    }

    // CREATE
    @PostMapping
    @PreAuthorize("hasRole('OWNER') or hasRole('SHELTER') or hasRole('ADMIN')")
    public ResponseEntity<Pet> create(@Valid @RequestBody Pet pet, Principal principal) {
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            if ("ROLE_OWNER".equals(user.getRole().name())) {
                pet.setOwner(user);
            } else if ("ROLE_SHELTER".equals(user.getRole().name())) {
                shelterRepository.findByManagedById(user.getId()).ifPresent(pet::setShelter);
            }
        }
        Pet saved = petService.savePet(pet);
        
        if (user != null) {
            activityService.logActivity(user.getUsername() + " registered a new pet: " + saved.getPetName(), "ALL");
        }
        
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // UPDATE
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER') or hasRole('SHELTER') or hasRole('ADMIN')")
    public ResponseEntity<Pet> update(
            @PathVariable Long id,
            @Valid @RequestBody Pet pet, Principal principal) {
        
        Pet updated = petService.updatePet(id, pet);
        User user = getAuthenticatedUser(principal);
        if (user != null) {
            activityService.logActivity(user.getUsername() + " updated pet: " + updated.getPetName(), "ALL");
        }
        return ResponseEntity.ok(updated);
    }

    // PATCH
    @PatchMapping("/{id}")
    public ResponseEntity<Pet> patch(
            @PathVariable Long id,
            @RequestBody Pet pet) {
        return ResponseEntity.ok(petService.patchPet(id, pet));
    }

    // DELETE
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER') or hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id, Principal principal) {
        try {
            Pet pet = petService.findById(id);
            petService.deletePet(id);
            User user = getAuthenticatedUser(principal);
            if (user != null && pet != null) {
                activityService.logActivity(user.getUsername() + " deleted pet: " + pet.getPetName(), "ALL");
            }
            return ResponseEntity.ok("Pet deleted successfully!");
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Cannot delete this pet because related records exist. Delete those records first.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("An error occurred.");
        }
    }

    @GetMapping("/crsf")
    public CsrfToken crsf(CsrfToken token) {
        return token;
    }
}