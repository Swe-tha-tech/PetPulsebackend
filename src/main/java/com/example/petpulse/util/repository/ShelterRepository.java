package com.example.petpulse.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.petpulse.entity.Shelter;

@Repository
public interface ShelterRepository
        extends JpaRepository<Shelter, Long> {

    /** Find the shelter assigned to a particular shelter manager by their user ID. */
    Optional<Shelter> findByManagedById(Long userId);
}