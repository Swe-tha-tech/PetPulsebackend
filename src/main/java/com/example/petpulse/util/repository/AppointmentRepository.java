package com.example.petpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.petpulse.entity.Appointment;

@Repository
public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {
    java.util.List<Appointment> findByVeterinarianId(Long vetId);
    java.util.List<Appointment> findByPet_OwnerId(Long ownerId);
}