package com.example.petpulse.exception;

public class TrainerNotFoundException extends RuntimeException {
    public TrainerNotFoundException(String errorMsg){
        super(errorMsg);
    }
}
