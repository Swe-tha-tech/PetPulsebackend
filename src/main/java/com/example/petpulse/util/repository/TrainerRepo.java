package com.example.petpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.petpulse.entity.Trainer;

public interface TrainerRepo extends JpaRepository<Trainer,Long>{
}
