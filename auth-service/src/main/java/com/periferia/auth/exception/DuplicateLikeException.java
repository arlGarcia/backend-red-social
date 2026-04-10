package com.periferia.auth.exception;

public class DuplicateLikeException extends RuntimeException {
    public DuplicateLikeException() {
        super("Ya diste like a esta publicación");
    }
}
