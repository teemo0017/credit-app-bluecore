package com.bluecore.credit.exception;

/** Se lanza cuando no existe el recurso solicitado. Mapeada a HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
