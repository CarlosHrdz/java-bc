package com.carloshrdz.demo.client.application;

public class DuplicateClientEmailException extends RuntimeException {
    public DuplicateClientEmailException(String email) {
        super("Client email already exists: " + email);
    }
}
