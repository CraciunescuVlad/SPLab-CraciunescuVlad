package com.example.studyplanner.service;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String what, Long id) {
        super(what + " with id " + id + " not found");
    }
}
