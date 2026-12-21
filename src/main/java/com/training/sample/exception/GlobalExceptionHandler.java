package com.training.sample.exception;

import com.training.sample.service.GeoLocationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final GeoLocationService geoLocationService;

    public GlobalExceptionHandler(GeoLocationService geoLocationService) {
        this.geoLocationService = geoLocationService;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("status", HttpStatus.NOT_FOUND.value());
        errorResponse.put("error", "Not Found");
        errorResponse.put("message", ex.getMessage());
        errorResponse.put("path", request.getRequestURI());
        errorResponse.put("clientLocation", geoLocationService.locate(request));

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /** Uniqueness rule violated on create (e.g. duplicate department name) -> 409 Conflict. */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateResource(
            DuplicateResourceException ex,
            HttpServletRequest request) {

        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("status", HttpStatus.CONFLICT.value());
        errorResponse.put("error", "Conflict");
        errorResponse.put("message", ex.getMessage());
        errorResponse.put("path", request.getRequestURI());

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    // ---------------------------------------------------------------------
    // Validation failures -> 400 Bad Request
    // ---------------------------------------------------------------------

    /** @Valid on a @RequestBody DTO failed (field-level constraints). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleBodyValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = new TreeMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            // Keep the first message per field so the response stays compact.
            fieldErrors.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }
        ex.getBindingResult().getGlobalErrors()
                .forEach(ge -> fieldErrors.putIfAbsent(ge.getObjectName(), ge.getDefaultMessage()));

        return badRequest("Request body validation failed", fieldErrors, request);
    }

    /** Constraints on @RequestParam / @PathVariable failed (controller annotated with @Validated). */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleParameterValidation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = new TreeMap<>();
        for (ConstraintViolation<?> v : ex.getConstraintViolations()) {
            // Property path looks like "getWeather.city"; keep only the parameter name.
            String path = v.getPropertyPath().toString();
            String param = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
            fieldErrors.putIfAbsent(param, v.getMessage());
        }

        return badRequest("Request parameter validation failed", fieldErrors, request);
    }

    /** Spring 6.1+ built-in method validation (used when @Validated is absent on the controller). */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Map<String, Object>> handleMethodValidation(
            HandlerMethodValidationException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = new TreeMap<>();
        ex.getParameterValidationResults().forEach(result -> {
            String name = result.getMethodParameter().getParameterName();
            result.getResolvableErrors().forEach(err ->
                    fieldErrors.putIfAbsent(name != null ? name : "parameter", err.getDefaultMessage()));
        });

        return badRequest("Request parameter validation failed", fieldErrors, request);
    }

    /** A required @RequestParam was not supplied at all. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = new TreeMap<>();
        fieldErrors.put(ex.getParameterName(),
                "Parameter '" + ex.getParameterName() + "' of type " + ex.getParameterType() + " is required");

        return badRequest("Missing request parameter", fieldErrors, request);
    }

    /** e.g. ?id=abc where a Long is expected. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        String expected = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "valid value";
        Map<String, String> fieldErrors = new TreeMap<>();
        fieldErrors.put(ex.getName(), "Value '" + ex.getValue() + "' is not a valid " + expected);

        return badRequest("Invalid request parameter type", fieldErrors, request);
    }

    /** Malformed or missing JSON body. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableBody(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = new TreeMap<>();
        fieldErrors.put("body", "Request body is missing or is not valid JSON");

        return badRequest("Malformed request body", fieldErrors, request);
    }

    private ResponseEntity<Map<String, Object>> badRequest(String message,
                                                           Map<String, String> fieldErrors,
                                                           HttpServletRequest request) {
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
        errorResponse.put("error", "Bad Request");
        errorResponse.put("message", message);
        errorResponse.put("path", request.getRequestURI());
        errorResponse.put("errors", fieldErrors);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
}
