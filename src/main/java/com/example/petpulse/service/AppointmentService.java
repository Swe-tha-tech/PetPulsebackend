package com.example.petpulse.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.petpulse.entity.Appointment;
import com.example.petpulse.entity.Pet;
import com.example.petpulse.entity.User;
import com.example.petpulse.exception.ResourceNotFoundException;
import com.example.petpulse.repository.AppointmentRepository;
import com.example.petpulse.repository.PetRepository;
import com.example.petpulse.repository.UserRepository;

@Service
public class AppointmentService {

    private final AppointmentRepository repository;
    private final PetRepository petRepository;
    private final UserRepository userRepository;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public AppointmentService(
            AppointmentRepository repository,
            PetRepository petRepository,
            UserRepository userRepository,
            org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {

        this.repository = repository;
        this.petRepository = petRepository;
        this.userRepository = userRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @jakarta.annotation.PostConstruct
    public void fixSchema() {
        try {
            jdbcTemplate.execute("ALTER TABLE appointments DROP FOREIGN KEY FK62dl3dvwsbveq3vv067becwmj;");
            jdbcTemplate.execute("ALTER TABLE appointments ADD CONSTRAINT FK_appointments_pet FOREIGN KEY (pet_id) REFERENCES pet(id);");
            System.out.println("Successfully fixed appointments foreign key constraint!");
        } catch (Exception e) {
            System.out.println("FK fix skipped: " + e.getMessage());
        }
    }

    // ================= CREATE =================
    public Appointment save(Appointment appointment) {

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null");
        }

        if (appointment.getPet() == null || appointment.getPet().getId() == null) {
            throw new IllegalArgumentException("Pet details are required");
        }

        if (appointment.getVeterinarian() == null || appointment.getVeterinarian().getId() == null) {
            throw new IllegalArgumentException("Veterinarian details are required");
        }

        Pet pet = petRepository.findById(appointment.getPet().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pet not found with id: " + appointment.getPet().getId()));

        User veterinarian = userRepository.findById(appointment.getVeterinarian().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Veterinarian not found with id: " + appointment.getVeterinarian().getId()));

        appointment.setPet(pet);
        appointment.setVeterinarian(veterinarian);

        if (appointment.getStatus() == null || appointment.getStatus().isBlank()) {
            appointment.setStatus("SCHEDULED");
        }

        return repository.save(appointment);
    }

    // ================= GET ALL =================
    public List<Appointment> getAll() {
        return repository.findAll();
    }

    // ================= GET BY ID =================
    public Appointment getAppointmentDetails(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid appointment ID");
        }

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Appointment not found with id: " + id));
    }

    // ================= UPDATE =================
    public Appointment updateAppointment(Long id, Appointment data) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid appointment ID");
        }

        if (data == null) {
            throw new IllegalArgumentException("Appointment data cannot be null");
        }

        Appointment viewData = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Appointment not found with id: " + id));

        if (data.getAppointmentDate() != null) {
            viewData.setAppointmentDate(data.getAppointmentDate());
        }

        if (data.getPurpose() != null && !data.getPurpose().isBlank()) {
            viewData.setPurpose(data.getPurpose());
        }

        if (data.getStatus() != null && !data.getStatus().isBlank()) {

            String status = data.getStatus().trim().toUpperCase();

            List<String> allowed = Arrays.asList(
                    "SCHEDULED",
                    "COMPLETED",
                    "CANCELLED",
                    "PENDING");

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
    public Appointment patchAppointment(Long id, Appointment data) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid appointment ID");
        }

        if (data == null) {
            throw new IllegalArgumentException("Appointment data cannot be null");
        }

        Appointment viewData = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Appointment not found with id: " + id));

        if (data.getAppointmentDate() != null) {
            viewData.setAppointmentDate(data.getAppointmentDate());
        }

        if (data.getPurpose() != null && !data.getPurpose().isBlank()) {
            viewData.setPurpose(data.getPurpose());
        }

        if (data.getStatus() != null && !data.getStatus().isBlank()) {

            String status = data.getStatus().trim().toUpperCase();

            List<String> allowed = Arrays.asList(
                    "SCHEDULED",
                    "COMPLETED",
                    "CANCELLED",
                    "PENDING");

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
    public Appointment getDelete(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid appointment ID");
        }

        Appointment deleteData = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Appointment not found with id: " + id));

        repository.delete(deleteData);

        return deleteData;
    }
}