package com.training.sample.exception;

/**
 * Thrown when a create request would violate a uniqueness rule
 * (e.g. a department with the same name already exists). Mapped to HTTP 409.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
