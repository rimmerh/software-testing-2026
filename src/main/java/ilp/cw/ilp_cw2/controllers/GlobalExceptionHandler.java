package ilp.cw.ilp_cw2.controllers;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.core.exc.StreamConstraintsException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Catches errors when @RequestBody can't parse the request JSON properly
    // Displays mispelled or missing field names 
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleJsonParseError(MethodArgumentNotValidException ex) {
        String errorMessages = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining("; "));

        return ResponseEntity.badRequest().body("Invalid JSON input: " + errorMessages);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleMalformedJson(HttpMessageNotReadableException ex) {
        String errorMsg = "Malformed JSON request";
        Throwable cause = ex.getCause();
        if (cause instanceof StreamConstraintsException) {
            errorMsg = "Request rejected: JSON nesting depth exceeds the safe limit (1000).";
        }
        else if (cause instanceof InvalidFormatException ife) {
            String field = ife.getPath().stream()
                    .map(JsonMappingException.Reference::getFieldName)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("."));
            errorMsg = "Invalid format for field '" + field + "': " + ife.getValue();
        } else if (cause instanceof JsonMappingException jme) {
            String field = jme.getPath().stream()
                    .map(JsonMappingException.Reference::getFieldName)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("."));
            errorMsg = "Missing or invalid field: '" + field + "'";
        }
        return ResponseEntity.badRequest().body(errorMsg);
    }

    @ExceptionHandler(java.time.DateTimeException.class)
    public ResponseEntity<String> handleDateTimeError(java.time.DateTimeException ex) {
        return ResponseEntity.badRequest().body("Invalid date value: " + ex.getMessage());
    }

    @ExceptionHandler(ArithmeticException.class)
    public ResponseEntity<String> handleArithmeticError(ArithmeticException ex) {
        return ResponseEntity.badRequest().body("The provided numbers are too large to process.");
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<String> handleMethodValidation(HandlerMethodValidationException ex) {
        // ex contains a list of ParameterValidationResults
        String errors = ex.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body("Validation failed: " + errors);
    }

    @ExceptionHandler(HttpMessageConversionException.class)
    public ResponseEntity<String> handleMessageConversion(HttpMessageConversionException ex) {
        // This catches structural mismatches like sending a string when an array is expected
        return ResponseEntity.badRequest()
                .body("Request body has an invalid structure. Please send a JSON array of delivery records.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAll(Exception ex) {
        // Log this!
        System.err.println("Unhandled exception: " + ex.getClass().getName());
        return ResponseEntity.internalServerError().body("An unexpected internal error occurred.");
    }

}