package com.epam.microservices.resource.exception;

import com.epam.microservices.resource.dto.ErrorResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class ResourceExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ResourceExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleBadRequest(IllegalArgumentException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage(), null);
    }

    @ExceptionHandler(InvalidSongMetadataException.class)
    public ResponseEntity<Object> handleInvalidMetadata(InvalidSongMetadataException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage(), exception.getDetails());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Object> handleNotFound(NoSuchElementException exception) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage(), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleInternalError(Exception exception) {
        log.error("Unexpected error", exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", null);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        String contentType = request.getHeader(HttpHeaders.CONTENT_TYPE);

        return error(HttpStatus.BAD_REQUEST,
                "Invalid file format: %s. Only MP3 files are allowed"
                        .formatted(contentType == null ? "unknown" : contentType),
                null);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        return error(HttpStatus.BAD_REQUEST, "Invalid MP3 file", null);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        return error(HttpStatus.BAD_REQUEST,
                "Required parameter '%s' is missing".formatted(exception.getParameterName()),
                null);
    }

    /** Gives every other Spring MVC error (unknown path, wrong method) the same body. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        HttpStatus resolved = HttpStatus.valueOf(status.value());

        return error(resolved, resolved.getReasonPhrase(), null);
    }

    private ResponseEntity<Object> error(HttpStatus status, String message, Map<String, String> details) {
        return ResponseEntity
                .status(status)
                .body(new ErrorResponseDto(message, details, String.valueOf(status.value())));
    }
}
