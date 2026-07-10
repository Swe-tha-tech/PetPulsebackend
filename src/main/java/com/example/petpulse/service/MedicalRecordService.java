package com.example.petpulse.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.petpulse.entity.MedicalRecord;
import com.example.petpulse.entity.Pet;
import com.example.petpulse.entity.User;
import com.example.petpulse.exception.ResourceNotFoundException;
import com.example.petpulse.repository.MedicalRecordRepository;
import com.example.petpulse.repository.PetRepository;
import com.example.petpulse.repository.UserRepository;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository repository;
    private final PetRepository petRepository;
    private final UserRepository userRepository;

    public MedicalRecordService(
            MedicalRecordRepository repository,
            PetRepository petRepository,
            UserRepository userRepository) {

        this.repository = repository;
        this.petRepository = petRepository;
        this.userRepository = userRepository;
    }

    // ================= CREATE =================
    public MedicalRecord save(MedicalRecord record) {

        if (record == null) {
            throw new IllegalArgumentException("Medical record cannot be null");
        }

        if (record.getPet() == null || record.getPet().getId() == null) {
            throw new IllegalArgumentException("Pet details are required");
        }

        if (record.getVeterinarian() == null || record.getVeterinarian().getId() == null) {
            throw new IllegalArgumentException("Veterinarian details are required");
        }

        Pet pet = petRepository.findById(record.getPet().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pet not found"));

        User veterinarian = userRepository.findById(record.getVeterinarian().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Veterinarian not found"));

        record.setPet(pet);
        record.setVeterinarian(veterinarian);

        if (record.getStatus() == null || record.getStatus().isBlank()) {
            record.setStatus("ACTIVE");
        }

        return repository.save(record);
    }

    // ================= GET ALL =================
    public List<MedicalRecord> getAll() {
        return repository.findAll();
    }

    // ================= GET BY ID =================
    public MedicalRecord getMedicalRecordDetails(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid medical record ID");
        }

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Medical Record not found with id: " + id));
    }

    // ================= UPDATE =================
    public MedicalRecord updateMedicalRecord(Long id, MedicalRecord data) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid medical record ID");
        }

        if (data == null) {
            throw new IllegalArgumentException("Medical record data cannot be null");
        }

        MedicalRecord viewData = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Medical Record not found with id: " + id));

        if (data.getDiagnosis() != null && !data.getDiagnosis().isBlank()) {
            viewData.setDiagnosis(data.getDiagnosis());
        }

        if (data.getPrescription() != null && !data.getPrescription().isBlank()) {
            viewData.setPrescription(data.getPrescription());
        }

        if (data.getVisitDate() != null) {
            viewData.setVisitDate(data.getVisitDate());
        }

        if (data.getStatus() != null && !data.getStatus().isBlank()) {

            String status = data.getStatus().trim().toUpperCase();

            List<String> allowed = Arrays.asList(
                    "ACTIVE",
                    "CLOSED",
                    "UNDER_TREATMENT");

            if (!allowed.contains(status)) {
                throw new IllegalArgumentException("Invalid status value");
            }

            viewData.setStatus(status);
        }

        if (data.getPet() != null && data.getPet().getId() != null) {

            Pet pet = petRepository.findById(data.getPet().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Pet not found"));

            viewData.setPet(pet);
        }

        if (data.getVeterinarian() != null && data.getVeterinarian().getId() != null) {

            User veterinarian = userRepository.findById(data.getVeterinarian().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Veterinarian not found"));

            viewData.setVeterinarian(veterinarian);
        }

        return repository.save(viewData);
    }

    // ================= PATCH =================
    public MedicalRecord patchMedicalRecord(Long id, MedicalRecord data) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid medical record ID");
        }

        if (data == null) {
            throw new IllegalArgumentException("Medical record data cannot be null");
        }

        MedicalRecord viewData = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Medical Record not found with id: " + id));

        if (data.getDiagnosis() != null && !data.getDiagnosis().isBlank()) {
            viewData.setDiagnosis(data.getDiagnosis());
        }

        if (data.getPrescription() != null && !data.getPrescription().isBlank()) {
            viewData.setPrescription(data.getPrescription());
        }

        if (data.getVisitDate() != null) {
            viewData.setVisitDate(data.getVisitDate());
        }

        if (data.getStatus() != null && !data.getStatus().isBlank()) {

            String status = data.getStatus().trim().toUpperCase();

            List<String> allowed = Arrays.asList(
                    "ACTIVE",
                    "CLOSED",
                    "UNDER_TREATMENT");

            if (!allowed.contains(status)) {
                throw new IllegalArgumentException("Invalid status value");
            }

            viewData.setStatus(status);
        }

        if (data.getPet() != null && data.getPet().getId() != null) {

            Pet pet = petRepository.findById(data.getPet().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Pet not found"));

            viewData.setPet(pet);
        }

        if (data.getVeterinarian() != null && data.getVeterinarian().getId() != null) {

            User veterinarian = userRepository.findById(data.getVeterinarian().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Veterinarian not found"));

            viewData.setVeterinarian(veterinarian);
        }

        return repository.save(viewData);
    }

    // ================= DELETE =================
    public MedicalRecord getDelete(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid medical record ID");
        }

        MedicalRecord deleteData = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Medical Record not found with id: " + id));

        repository.delete(deleteData);

        return deleteData;
    }
}