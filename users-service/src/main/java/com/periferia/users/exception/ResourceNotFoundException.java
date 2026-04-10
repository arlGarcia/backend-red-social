package com.periferia.users.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, String identifier) {
        super(resource + " no encontrado con identificador: " + identifier);
    }
}
