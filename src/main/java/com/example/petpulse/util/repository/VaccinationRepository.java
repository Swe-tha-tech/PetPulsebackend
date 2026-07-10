package com.example.petpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.petpulse.entity.Vaccination;

public interface VaccinationRepository
        extends JpaRepository<Vaccination, Long> {
    java.util.List<Vaccination> findByPet_OwnerId(Long ownerId);
}