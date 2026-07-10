package com.example.petpulse.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.petpulse.entity.Pet;
import com.example.petpulse.entity.Vaccination;
import com.example.petpulse.exception.ResourceNotFoundException;
import com.example.petpulse.repository.PetRepository;
import com.example.petpulse.repository.VaccinationRepository;

@Service
public class VaccinationService {

    private final VaccinationRepository vaccinationRepository;
    private final PetRepository petRepository;

    public VaccinationService(
            VaccinationRepository vaccinationRepository,
            PetRepository petRepository) {

        this.vaccinationRepository = vaccinationRepository;
        this.petRepository = petRepository;
    }

    // ================= CREATE =================
    public Vaccination save(Vaccination vaccination) {

        if (vaccination == null) {
            throw new IllegalArgumentException("Vaccination cannot be null");
        }

        if (vaccination.getPet() == null || vaccination.getPet().getId() == null) {
            throw new IllegalArgumentException("Pet details are required");
        }

        Pet pet = petRepository.findById(vaccination.getPet().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pet not found with id: " + vaccination.getPet().getId()));

        vaccination.setPet(pet);

        if (vaccination.getVaccineName() == null || vaccination.getVaccineName().isBlank()) {
            throw new IllegalArgumentException("Vaccine name is required");
        }

        if (vaccination.getStatus() == null || vaccination.getStatus().isBlank()) {
            vaccination.setStatus("SCHEDULED");
        }

        return vaccinationRepository.save(vaccination);
    }

    // ================= GET ALL =================
    public List<Vaccination> getAll() {
        return vaccinationRepository.findAll();
    }

    // ================= GET BY ID =================
    public Vaccination getVaccinationById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid vaccination ID");
        }

        return vaccinationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vaccination not found with id: " + id));
    }

    // ================= UPDATE =================
    public Vaccination updateVaccination(Long id, Vaccination vaccination) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid vaccination ID");
        }

        if (vaccination == null) {
            throw new IllegalArgumentException("Vaccination data cannot be null");
        }

        Vaccination existingVaccination = vaccinationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vaccination not found with id: " + id));

        if (vaccination.getVaccineName() != null && !vaccination.getVaccineName().isBlank()) {
            existingVaccination.setVaccineName(vaccination.getVaccineName());
        }

        if (vaccination.getVaccinationDate() != null) {
            existingVaccination.setVaccinationDate(vaccination.getVaccinationDate());
        }

        if (vaccination.getNextDueDate() != null) {
            existingVaccination.setNextDueDate(vaccination.getNextDueDate());
        }

        if (vaccination.getStatus() != null && !vaccination.getStatus().isBlank()) {

            String status = vaccination.getStatus().trim().toUpperCase();

            List<String> allowed = Arrays.asList(
                    "SCHEDULED",
                    "COMPLETED",
                    "PENDING",
                    "CANCELLED");

            if (!allowed.contains(status)) {
                throw new IllegalArgumentException("Invalid status value");
            }

            existingVaccination.setStatus(status);
        }

        if (vaccination.getPet() != null && vaccination.getPet().getId() != null) {

            Pet pet = petRepository.findById(vaccination.getPet().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Pet not found with id: " + vaccination.getPet().getId()));

            existingVaccination.setPet(pet);
        }

        return vaccinationRepository.save(existingVaccination);
    }

    // ================= PATCH =================
    public Vaccination patchVaccination(Long id, Vaccination vaccination) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid vaccination ID");
        }

        if (vaccination == null) {
            throw new IllegalArgumentException("Vaccination data cannot be null");
        }

        Vaccination existingVaccination = vaccinationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vaccination not found with id: " + id));

        if (vaccination.getVaccineName() != null && !vaccination.getVaccineName().isBlank()) {
            existingVaccination.setVaccineName(vaccination.getVaccineName());
        }

        if (vaccination.getVaccinationDate() != null) {
            existingVaccination.setVaccinationDate(vaccination.getVaccinationDate());
        }

        if (vaccination.getNextDueDate() != null) {
            existingVaccination.setNextDueDate(vaccination.getNextDueDate());
        }

        if (vaccination.getStatus() != null && !vaccination.getStatus().isBlank()) {

            String status = vaccination.getStatus().trim().toUpperCase();

            List<String> allowed = Arrays.asList(
                    "SCHEDULED",
                    "COMPLETED",
                    "PENDING",
                    "CANCELLED");

            if (!allowed.contains(status)) {
                throw new IllegalArgumentException("Invalid status value");
            }

            existingVaccination.setStatus(status);
        }

        if (vaccination.getPet() != null && vaccination.getPet().getId() != null) {

            Pet pet = petRepository.findById(vaccination.getPet().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Pet not found with id: " + vaccination.getPet().getId()));

            existingVaccination.setPet(pet);
        }

        return vaccinationRepository.save(existingVaccination);
    }

    // ================= DELETE =================
    public void deleteVaccination(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid vaccination ID");
        }

        Vaccination vaccination = vaccinationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vaccination not found with id: " + id));

        vaccinationRepository.delete(vaccination);
    }
}