package com.example.petpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.petpulse.entity.Pet;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {
    java.util.List<Pet> findByOwnerId(Long ownerId);
    java.util.List<Pet> findByShelterId(Long shelterId);
    java.util.List<Pet> findByAvailableForAdoptionTrue();

    @Query("SELECT p FROM Pet p WHERE p.availableForAdoption = true AND (p.owner IS NULL OR p.owner.id != :ownerId)")
    java.util.List<Pet> findAdoptablePetsExcludingOwner(@Param("ownerId") Long ownerId);
}

