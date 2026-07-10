package com.example.petpulse.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.petpulse.entity.AdoptionRequest;
import com.example.petpulse.entity.Pet;
import com.example.petpulse.entity.User;
import com.example.petpulse.exception.BusinessValidationException;
import com.example.petpulse.exception.ResourceNotFoundException;
import com.example.petpulse.repository.AdoptionRequestRepository;
import com.example.petpulse.repository.PetRepository;
import com.example.petpulse.repository.UserRepository;

@Service
public class AdoptionRequestService {

    private final AdoptionRequestRepository repository;
    private final PetRepository petRepository;
    private final UserRepository userRepository;

    public AdoptionRequestService(
            AdoptionRequestRepository repository,
            PetRepository petRepository,
            UserRepository userRepository) {

        this.repository = repository;
        this.petRepository = petRepository;
        this.userRepository = userRepository;
    }

    // ================= CREATE =================
    public AdoptionRequest save(AdoptionRequest request) {

        if (request == null) {
            throw new BusinessValidationException("Adoption request cannot be null");
        }

        if (request.getPet() == null || request.getPet().getId() == null) {
            throw new BusinessValidationException("Pet ID is required");
        }

        if (request.getApplicant() == null || request.getApplicant().getId() == null) {
            throw new BusinessValidationException("Applicant ID is required");
        }

        Pet pet = petRepository.findById(request.getPet().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pet not found"));

        User applicant = userRepository.findById(request.getApplicant().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Applicant not found"));

        if (!Boolean.TRUE.equals(pet.getAvailableForAdoption())) {
            throw new BusinessValidationException("Pet is already adopted");
        }
        
        if (pet.getOwner() != null && pet.getOwner().getId().equals(applicant.getId())) {
            throw new BusinessValidationException("You cannot adopt your own pet");
        }
        
        if (repository.existsByPetIdAndApplicantIdAndStatus(pet.getId(), applicant.getId(), "PENDING")) {
            throw new BusinessValidationException("You already have a pending request for this pet");
        }

        request.setPet(pet);
        request.setApplicant(applicant);

        if (request.getStatus() == null || request.getStatus().isBlank()) {
            request.setStatus("PENDING");
        }

        return repository.save(request);
    }

    // ================= GET ALL =================
    public List<AdoptionRequest> getAll() {
        return repository.findAll();
    }

    // ================= GET BY ID =================
    public AdoptionRequest getRequestDetails(Long id) {

        if (id == null || id <= 0) {
            throw new BusinessValidationException("Invalid request ID");
        }

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Request not found"));
    }

    // ================= UPDATE =================
    public AdoptionRequest updateRequest(Long id, AdoptionRequest data) {

        AdoptionRequest request = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Request not found"));

        if (data.getRequestDate() != null) {
            request.setRequestDate(data.getRequestDate());
        }

        if (data.getStatus() == null || data.getStatus().isBlank()) {
            throw new BusinessValidationException("Status cannot be empty");
        }

        String status = data.getStatus().toUpperCase();

        List<String> allowedStatuses =
                Arrays.asList("PENDING", "APPROVED", "REJECTED");

        if (!allowedStatuses.contains(status)) {
            throw new BusinessValidationException("Invalid status value");
        }

        request.setStatus(status);

        if ("APPROVED".equals(status)) {

            Pet pet = request.getPet();

            if (!Boolean.TRUE.equals(pet.getAvailableForAdoption())) {
                throw new BusinessValidationException("Pet already adopted");
            }

            pet.setAvailableForAdoption(false);
            pet.setOwner(request.getApplicant());
            petRepository.save(pet);
            
            // Reject competing requests
            List<AdoptionRequest> pendingRequests = repository.findByPetIdAndStatus(pet.getId(), "PENDING");
            for (AdoptionRequest pendingReq : pendingRequests) {
                if (!pendingReq.getId().equals(request.getId())) {
                    pendingReq.setStatus("REJECTED");
                    repository.save(pendingReq);
                }
            }
        }

        return repository.save(request);
    }

    // ================= PATCH =================
    public AdoptionRequest patchRequest(Long id, AdoptionRequest data) {

        AdoptionRequest request = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Request not found"));

        if (data.getRequestDate() != null) {
            request.setRequestDate(data.getRequestDate());
        }

        if (data.getStatus() != null && !data.getStatus().isBlank()) {

            String status = data.getStatus().toUpperCase();

            List<String> allowedStatuses =
                    Arrays.asList("PENDING", "APPROVED", "REJECTED");

            if (!allowedStatuses.contains(status)) {
                throw new BusinessValidationException("Invalid status value");
            }

            request.setStatus(status);

            if ("APPROVED".equals(status)) {

                Pet pet = request.getPet();

                if (!Boolean.TRUE.equals(pet.getAvailableForAdoption())) {
                    throw new BusinessValidationException("Pet already adopted");
                }

                pet.setAvailableForAdoption(false);
                pet.setOwner(request.getApplicant());
                petRepository.save(pet);
                
                // Reject competing requests
                List<AdoptionRequest> pendingRequests = repository.findByPetIdAndStatus(pet.getId(), "PENDING");
                for (AdoptionRequest pendingReq : pendingRequests) {
                    if (!pendingReq.getId().equals(request.getId())) {
                        pendingReq.setStatus("REJECTED");
                        repository.save(pendingReq);
                    }
                }
            }
        }

        if (data.getPet() != null && data.getPet().getId() != null) {
            Pet pet = petRepository.findById(data.getPet().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Pet not found"));
            request.setPet(pet);
        }

        if (data.getApplicant() != null && data.getApplicant().getId() != null) {
            User applicant = userRepository.findById(data.getApplicant().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Applicant not found"));
            request.setApplicant(applicant);
        }

        return repository.save(request);
    }

    // ================= DELETE =================
    public void deleteRequest(Long id) {

        AdoptionRequest request = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Request not found"));

        repository.delete(request);
    }
}