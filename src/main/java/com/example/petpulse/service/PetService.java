package com.example.petpulse.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.petpulse.entity.Pet;
import com.example.petpulse.exception.ResourceNotFoundException;
import com.example.petpulse.repository.PetRepository;

@Service
public class PetService {

    private final PetRepository petRepository;

    public PetService(PetRepository petRepository) {
        this.petRepository = petRepository;
    }

    // ================= GET ALL =================
    public List<Pet> getAllPets() {
        return petRepository.findAll();
    }

    // ================= GET BY ID =================
    public Pet findById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid pet ID");
        }

        return petRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pet not found with id: " + id));
    }

    // ================= CREATE =================
    public Pet savePet(Pet pet) {

        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null");
        }

        return petRepository.save(pet);
    }

    // ================= UPDATE =================
    public Pet updatePet(Long id, Pet petDetails) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid pet ID");
        }

        Pet existingPet = petRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pet not found with id: " + id));

        existingPet.setPetName(petDetails.getPetName());
        existingPet.setSpecies(petDetails.getSpecies());
        existingPet.setAge(petDetails.getAge());
        existingPet.setBreed(petDetails.getBreed());
        existingPet.setGender(petDetails.getGender());
        existingPet.setImageUrl(petDetails.getImageUrl());
        existingPet.setAvailableForAdoption(petDetails.getAvailableForAdoption());

        return petRepository.save(existingPet);
    }

    // ================= PATCH =================
    public Pet patchPet(Long id, Pet patch) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid pet ID");
        }

        Pet existingPet = petRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pet not found with id: " + id));

        if (patch.getPetName() != null)
            existingPet.setPetName(patch.getPetName());

        if (patch.getSpecies() != null)
            existingPet.setSpecies(patch.getSpecies());

        if (patch.getAge() != null)
            existingPet.setAge(patch.getAge());

        if (patch.getBreed() != null)
            existingPet.setBreed(patch.getBreed());

        if (patch.getGender() != null)
            existingPet.setGender(patch.getGender());

        if (patch.getImageUrl() != null)
            existingPet.setImageUrl(patch.getImageUrl());

        if (patch.getAvailableForAdoption() != null)
            existingPet.setAvailableForAdoption(patch.getAvailableForAdoption());

        return petRepository.save(existingPet);
    }

    // ================= DELETE =================
    public void deletePet(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid pet ID");
        }

        Pet pet = petRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pet not found with id: " + id));

        petRepository.delete(pet);
    }
}