package org.pshenko.springboot.exception.pet;

import jakarta.persistence.EntityNotFoundException;

public class PetNotFoundException extends EntityNotFoundException {
    public PetNotFoundException(String message) {
        super(message);
    }
}
