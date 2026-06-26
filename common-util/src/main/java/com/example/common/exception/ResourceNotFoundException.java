package com.example.common.exception;

/**
 * Thrown when a requested resource (e.g. a Product) cannot be found.
 * Caught centrally by the API module's global exception handler and
 * translated into a 404 response.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " not found with id: " + id);
    }
}
