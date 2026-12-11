package ilp.cw.ilp_cw2.controllers;

import com.fasterxml.jackson.core.exc.StreamConstraintsException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Every error response has this shape: {"status": 400, "message": "...", "timestamp": "2026-12-11T10:15:30.123Z"}
    // The timestamp is an ISO-8601 string so it doesn't depend on how the app's ObjectMapper is configured
    public record ApiError(int status, String message, String timestamp) {}

    // ---------- request body / validation errors (400) ----------

    // Catches errors when @RequestBody can't parse the request JSON properly
    // Displays mispelled or missing field names
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleJsonParseError(MethodArgumentNotValidException ex) {
        String errorMessages = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return error(HttpStatus.BAD_REQUEST, "Invalid JSON input: " + errorMessages);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleMalformedJson(HttpMessageNotReadableException ex) {
        String errorMsg = "Malformed JSON request";
        Throwable cause = ex.getCause();
        if (cause instanceof StreamConstraintsException) {
            errorMsg = "Request rejected: JSON nesting depth exceeds the safe limit (1000).";
        } else if (cause instanceof InvalidFormatException ife) {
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
        return error(HttpStatus.BAD_REQUEST, errorMsg);
    }

    @ExceptionHandler(java.time.DateTimeException.class)
    public ResponseEntity<ApiError> handleDateTimeError(java.time.DateTimeException ex) {
        return error(HttpStatus.BAD_REQUEST, "Invalid date value: " + ex.getMessage());
    }

    @ExceptionHandler(ArithmeticException.class)
    public ResponseEntity<ApiError> handleArithmeticError(ArithmeticException ex) {
        return error(HttpStatus.BAD_REQUEST, "The provided numbers are too large to process.");
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiError> handleMethodValidation(HandlerMethodValidationException ex) {
        // ex contains a list of ParameterValidationResults
        String errors = ex.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, "Validation failed: " + errors);
    }

    @ExceptionHandler(HttpMessageConversionException.class)
    public ResponseEntity<ApiError> handleMessageConversion(HttpMessageConversionException ex) {
        // This catches structural mismatches like sending a string when an array is expected
        return error(HttpStatus.BAD_REQUEST,
                "Request body has an invalid structure. Please send a JSON array of delivery records.");
    }

    // A path variable that can't be converted, e.g. /dronesWithCooling/banana
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return error(HttpStatus.BAD_REQUEST, "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'");
    }

    // ---------- routing / protocol errors ----------

    // e.g. GET on a POST-only endpoint
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        ResponseEntity.BodyBuilder response = json(HttpStatus.METHOD_NOT_ALLOWED);
        String message = "HTTP method '" + ex.getMethod() + "' is not supported for this endpoint.";

        Set<HttpMethod> supported = ex.getSupportedHttpMethods();
        if (supported != null && !supported.isEmpty()) {
            response.allow(supported.toArray(HttpMethod[]::new));   // sets the Allow header, as 405 responses should
            message += " Supported methods: "
                    + supported.stream().map(HttpMethod::name).sorted().collect(Collectors.joining(", "));
        }
        return response.body(apiError(HttpStatus.METHOD_NOT_ALLOWED, message));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
        String sent = ex.getContentType() == null ? "(none)" : ex.getContentType().toString();
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Content type '" + sent + "' is not supported. Send application/json.");
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ApiError> handleNotAcceptable(HttpMediaTypeNotAcceptableException ex) {
        return error(HttpStatus.NOT_ACCEPTABLE, "This endpoint can only respond with application/json.");
    }

    // Unknown URL (Spring 6.1+ raises this instead of a bare 404)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoResource(NoResourceFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "No endpoint found at '/" + ex.getResourcePath() + "'");
    }

    // Anything the controllers throw deliberately, e.g. new ResponseStatusException(HttpStatus.BAD_REQUEST, "...")
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        return error(status != null ? status : HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getReason() != null ? ex.getReason() : "Request failed");
    }

    // ---------- last resort (500) ----------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAll(Exception ex) {
        log.error("Unhandled exception: {}", ex.getClass().getName(), ex);   // full stack trace goes to the log, not the client
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected internal error occurred.");
    }

    // ---------- helpers ----------

    // Content type is set explicitly so the error body is always JSON, whatever the client's Accept header says
    private static ResponseEntity.BodyBuilder json(HttpStatus status) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON);
    }

    private static ApiError apiError(HttpStatus status, String message) {
        return new ApiError(status.value(), message, Instant.now().toString());
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String message) {
        return json(status).body(apiError(status, message));
    }
}
