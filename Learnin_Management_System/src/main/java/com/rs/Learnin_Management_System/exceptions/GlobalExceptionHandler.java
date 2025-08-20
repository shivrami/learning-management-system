//package com.rs.Learnin_Management_System.exceptions;
//
//import java.net.BindException;
//import java.nio.file.AccessDeniedException;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.Map;
//
//import javax.naming.AuthenticationException;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.http.converter.HttpMessageNotReadableException;
//import org.springframework.validation.FieldError;
//import org.springframework.web.HttpRequestMethodNotSupportedException;
//import org.springframework.web.bind.MethodArgumentNotValidException;
//import org.springframework.web.bind.MissingServletRequestParameterException;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//import org.springframework.web.context.request.WebRequest;
//import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
//import org.springframework.web.multipart.MaxUploadSizeExceededException;
//
//import io.jsonwebtoken.lang.Arrays;
//import jakarta.validation.ConstraintViolation;
//import jakarta.validation.ConstraintViolationException;
//import lombok.extern.slf4j.Slf4j;
//
//@RestControllerAdvice
//@Slf4j
//public class GlobalExceptionHandler {
//    
//    /**
//     * Handle ResourceNotFoundException
//     */
//    @ExceptionHandler(ResourceNotFoundException.class)
//    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
//            ResourceNotFoundException ex, WebRequest request) {
//        
//        log.error("Resource not found: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.NOT_FOUND.value())
//                .error("Resource Not Found")
//                .message(ex.getMessage())
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
//    }
//    
//    /**
//     * Handle BadRequestException
//     */
//    @ExceptionHandler(BadRequestException.class)
//    public ResponseEntity<ErrorResponse> handleBadRequestException(
//            BadRequestException ex, WebRequest request) {
//        
//        log.error("Bad request: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.BAD_REQUEST.value())
//                .error("Bad Request")
//                .message(ex.getMessage())
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
//    }
//    
//    /**
//     * Handle UnauthorizedException
//     */
//    @ExceptionHandler(UnauthorizedException.class)
//    public ResponseEntity<ErrorResponse> handleUnauthorizedException(
//            UnauthorizedException ex, WebRequest request) {
//        
//        log.error("Unauthorized access: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.UNAUTHORIZED.value())
//                .error("Unauthorized")
//                .message(ex.getMessage())
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
//    }
//    
//    /**
//     * Handle ForbiddenException
//     */
//    @ExceptionHandler(ForbiddenException.class)
//    public ResponseEntity<ErrorResponse> handleForbiddenException(
//            ForbiddenException ex, WebRequest request) {
//        
//        log.error("Forbidden access: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.FORBIDDEN.value())
//                .error("Forbidden")
//                .message(ex.getMessage())
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
//    }
//    
//    /**
//     * Handle ResourceAlreadyExistsException
//     */
//    @ExceptionHandler(ResourceAlreadyExistsException.class)
//    public ResponseEntity<ErrorResponse> handleResourceAlreadyExistsException(
//            ResourceAlreadyExistsException ex, WebRequest request) {
//        
//        log.error("Resource already exists: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.CONFLICT.value())
//                .error("Resource Already Exists")
//                .message(ex.getMessage())
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
//    }
//    
//    /**
//     * Handle PaymentException
//     */
//    @ExceptionHandler(PaymentException.class)
//    public ResponseEntity<ErrorResponse> handlePaymentException(
//            PaymentException ex, WebRequest request) {
//        
//        log.error("Payment failed: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.PAYMENT_REQUIRED.value())
//                .error("Payment Required")
//                .message(ex.getMessage())
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.PAYMENT_REQUIRED);
//    }
//    
//    /**
//     * Handle ValidationException
//     */
//    @ExceptionHandler(ValidationException.class)
//    public ResponseEntity<ErrorResponse> handleValidationException(
//            ValidationException ex, WebRequest request) {
//        
//        log.error("Validation failed: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.UNPROCESSABLE_ENTITY.value())
//                .error("Validation Failed")
//                .message(ex.getMessage())
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.UNPROCESSABLE_ENTITY);
//    }
//    
//    /**
//     * Handle BusinessLogicException
//     */
//    @ExceptionHandler(BusinessLogicException.class)
//    public ResponseEntity<ErrorResponse> handleBusinessLogicException(
//            BusinessLogicException ex, WebRequest request) {
//        
//        log.error("Business logic error: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.UNPROCESSABLE_ENTITY.value())
//                .error("Business Logic Error")
//                .message(ex.getMessage())
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.UNPROCESSABLE_ENTITY);
//    }
//    
//    /**
//     * Handle ExternalServiceException
//     */
//    @ExceptionHandler(ExternalServiceException.class)
//    public ResponseEntity<ErrorResponse> handleExternalServiceException(
//            ExternalServiceException ex, WebRequest request) {
//        
//        log.error("External service error: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.SERVICE_UNAVAILABLE.value())
//                .error("Service Unavailable")
//                .message(ex.getMessage())
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.SERVICE_UNAVAILABLE);
//    }
//    
//    /**
//     * Handle MethodArgumentNotValidException (Bean Validation)
//     */
//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
//            MethodArgumentNotValidException ex, WebRequest request) {
//        
//        log.error("Method argument not valid: {}", ex.getMessage());
//        
//        Map<String, String> validationErrors = new HashMap<>();
//        ex.getBindingResult().getAllErrors().forEach(error -> {
//            String fieldName = ((FieldError) error).getField();
//            String errorMessage = error.getDefaultMessage();
//            validationErrors.put(fieldName, errorMessage);
//        });
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.BAD_REQUEST.value())
//                .error("Validation Failed")
//                .message("Invalid input parameters")
//                .validationErrors(validationErrors)
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
//    }
//    
//    /**
//     * Handle BindException
//     */
//    @ExceptionHandler(BindException.class)
//    public ResponseEntity<ErrorResponse> handleBindException(
//            BindException ex, WebRequest request) {
//        
//        log.error("Bind exception: {}", ex.getMessage());
//        
//        Map<String, String> validationErrors = new HashMap<>();
//        
//     
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.BAD_REQUEST.value())
//                .error("Binding Failed")
//                .message("Invalid request parameters")
//                .validationErrors(validationErrors)
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
//    }
//    
//    /**
//     * Handle ConstraintViolationException
//     */
//    @ExceptionHandler(ConstraintViolationException.class)
//    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
//            ConstraintViolationException ex, WebRequest request) {
//        
//        log.error("Constraint violation: {}", ex.getMessage());
//        
//        Map<String, String> validationErrors = new HashMap<>();
//        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
//            String fieldName = violation.getPropertyPath().toString();
//            String errorMessage = violation.getMessage();
//            validationErrors.put(fieldName, errorMessage);
//        }
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.BAD_REQUEST.value())
//                .error("Constraint Violation")
//                .message("Validation constraints violated")
//                .validationErrors(validationErrors)
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
//    }
//    
//    /**
//     * Handle AuthenticationException
//     */
//    @ExceptionHandler(AuthenticationException.class)
//    public ResponseEntity<ErrorResponse> handleAuthenticationException(
//            AuthenticationException ex, WebRequest request) {
//        
//        log.error("Authentication failed: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.UNAUTHORIZED.value())
//                .error("Authentication Failed")
//                .message("Invalid credentials")
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
//    }
//    
//    /**
//     * Handle AccessDeniedException
//     */
//    @ExceptionHandler(AccessDeniedException.class)
//    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
//            AccessDeniedException ex, WebRequest request) {
//        
//        log.error("Access denied: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.FORBIDDEN.value())
//                .error("Access Denied")
//                .message("You don't have permission to access this resource")
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
//    }
//    
//    /**
//     * Handle MethodArgumentTypeMismatchException
//     */
//    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
//    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(
//            MethodArgumentTypeMismatchException ex, WebRequest request) {
//        
//        log.error("Method argument type mismatch: {}", ex.getMessage());
//        
//        String message = String.format("Invalid value '%s' for parameter '%s'. Expected type: %s",
//                ex.getValue(), ex.getName(), ex.getRequiredType().getSimpleName());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.BAD_REQUEST.value())
//                .error("Invalid Parameter Type")
//                .message(message)
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
//    }
//    
//    /**
//     * Handle MissingServletRequestParameterException
//     */
//    @ExceptionHandler(MissingServletRequestParameterException.class)
//    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(
//            MissingServletRequestParameterException ex, WebRequest request) {
//        
//        log.error("Missing request parameter: {}", ex.getMessage());
//        
//        String message = String.format("Missing required parameter: '%s' of type %s",
//                ex.getParameterName(), ex.getParameterType());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.BAD_REQUEST.value())
//                .error("Missing Parameter")
//                .message(message)
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
//    }
//    
//    /**
//     * Handle HttpRequestMethodNotSupportedException
//     */
//    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
//    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(
//            HttpRequestMethodNotSupportedException ex, WebRequest request) {
//        
//        log.error("HTTP method not supported: {}", ex.getMessage());
//        
//        String message = String.format("HTTP method '%s' is not supported for this endpoint. Supported methods: %s");
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.METHOD_NOT_ALLOWED.value())
//                .error("Method Not Allowed")
//                .message(message)
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.METHOD_NOT_ALLOWED);
//    }
//    
//    /**
//     * Handle HttpMessageNotReadableException
//     */
//    @ExceptionHandler(HttpMessageNotReadableException.class)
//    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
//            HttpMessageNotReadableException ex, WebRequest request) {
//        
//        log.error("HTTP message not readable: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.BAD_REQUEST.value())
//                .error("Malformed JSON")
//                .message("Invalid JSON format in request body")
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
//    }
//    
//    /**
//     * Handle MaxUploadSizeExceededException
//     */
//    @ExceptionHandler(MaxUploadSizeExceededException.class)
//    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceededException(
//            MaxUploadSizeExceededException ex, WebRequest request) {
//        
//        log.error("File size exceeded: {}", ex.getMessage());
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.PAYLOAD_TOO_LARGE.value())
//                .error("File Too Large")
//                .message("Uploaded file size exceeds the maximum allowed limit")
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.PAYLOAD_TOO_LARGE);
//    }
//    
//    /**
//     * Handle all other exceptions
//     */
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ErrorResponse> handleGlobalException(
//            Exception ex, WebRequest request) {
//        
//        log.error("Unexpected error occurred: ", ex);
//        
//        ErrorResponse errorResponse = ErrorResponse.builder()
//                .timestamp(LocalDateTime.now())
//                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
//                .error("Internal Server Error")
//                .message("An unexpected error occurred. Please try again later.")
//                .path(request.getDescription(false).replace("uri=", ""))
//                .build();
//        
//        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//    
//    /**
//     * Error response class
//     */
//    public static class ErrorResponse {
//        private LocalDateTime timestamp;
//        private int status;
//        private String error;
//        private String message;
//        private String path;
//        private Map<String, String> validationErrors;
//        
//        public static ErrorResponseBuilder builder() {
//            return new ErrorResponseBuilder();
//        }
//        
//        // Constructors
//        public ErrorResponse() {}
//        
//        public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {
//            this.timestamp = timestamp;
//            this.status = status;
//            this.error = error;
//            this.message = message;
//            this.path = path;
//        }
//        
//        // Getters and Setters
//        public LocalDateTime getTimestamp() { return timestamp; }
//        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
//        
//        public int getStatus() { return status; }
//        public void setStatus(int status) { this.status = status; }
//        
//        public String getError() { return error; }
//        public void setError(String error) { this.error = error; }
//        
//        public String getMessage() { return message; }
//        public void setMessage(String message) { this.message = message; }
//        
//        public String getPath() { return path; }
//        public void setPath(String path) { this.path = path; }
//        
//        public Map<String, String> getValidationErrors() { return validationErrors; }
//        public void setValidationErrors(Map<String, String> validationErrors) { this.validationErrors = validationErrors; }
//        
//        // Builder class
//        public static class ErrorResponseBuilder {
//            private LocalDateTime timestamp;
//            private int status;
//            private String error;
//            private String message;
//            private String path;
//            private Map<String, String> validationErrors;
//            
//            public ErrorResponseBuilder timestamp(LocalDateTime timestamp) {
//                this.timestamp = timestamp;
//                return this;
//            }
//            
//            public ErrorResponseBuilder status(int status) {
//                this.status = status;
//                return this;
//            }
//            
//            public ErrorResponseBuilder error(String error) {
//                this.error = error;
//                return this;
//            }
//            
//            public ErrorResponseBuilder message(String message) {
//                this.message = message;
//                return this;
//            }
//            
//            public ErrorResponseBuilder path(String path) {
//                this.path = path;
//                return this;
//            }
//            
//            public ErrorResponseBuilder validationErrors(Map<String, String> validationErrors) {
//                this.validationErrors = validationErrors;
//                return this;
//            }
//            
//            public ErrorResponse build() {
//                ErrorResponse errorResponse = new ErrorResponse();
//                errorResponse.setTimestamp(this.timestamp);
//                errorResponse.setStatus(this.status);
//                errorResponse.setError(this.error);
//                errorResponse.setMessage(this.message);
//                errorResponse.setPath(this.path);
//                errorResponse.setValidationErrors(this.validationErrors);
//                return errorResponse;
//            }
//        }
//    }
//}