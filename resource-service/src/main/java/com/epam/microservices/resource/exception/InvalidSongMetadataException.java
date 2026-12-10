package com.epam.microservices.resource.exception;

import java.util.Map;

public class InvalidSongMetadataException extends RuntimeException {

    private final transient Map<String, String> details;

    public InvalidSongMetadataException(Map<String, String> details) {
        super("Validation error");
        this.details = details;
    }

    public Map<String, String> getDetails() {
        return details;
    }
}
