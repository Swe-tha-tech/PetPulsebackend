package com.example.petpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.petpulse.entity.AdoptionRequest;

@Repository
public interface AdoptionRequestRepository
        extends JpaRepository<AdoptionRequest, Long> {
    java.util.List<AdoptionRequest> findByApplicantId(Long applicantId);
    java.util.List<AdoptionRequest> findByPet_ShelterId(Long shelterId);
    java.util.List<AdoptionRequest> findByPet_OwnerId(Long ownerId);
    java.util.List<AdoptionRequest> findByPetIdAndStatus(Long petId, String status);
    boolean existsByPetIdAndApplicantIdAndStatus(Long petId, Long applicantId, String status);
}