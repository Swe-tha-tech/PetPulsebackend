package com.example.petpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.petpulse.entity.MedicalRecord;

@Repository
public interface MedicalRecordRepository
        extends JpaRepository<MedicalRecord, Long> {
    java.util.List<MedicalRecord> findByVeterinarianId(Long vetId);
    java.util.List<MedicalRecord> findByPet_OwnerId(Long ownerId);
}