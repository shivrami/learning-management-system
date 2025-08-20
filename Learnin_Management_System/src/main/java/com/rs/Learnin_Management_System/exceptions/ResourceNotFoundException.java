package com.rs.Learnin_Management_System.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    
    private String resourceName;
    private String fieldName;
    private Object fieldValue;
	private static final long serialVersionUID = 1L;
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s : '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
    
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public String getResourceName() {
        return resourceName;
    }
    
    public String getFieldName() {
        return fieldName;
    }
    
    public Object getFieldValue() {
        return fieldValue;
    }
}

///**
// * Exception thrown when a bad request is made
// */
//@ResponseStatus(value = HttpStatus.BAD_REQUEST)
//public class BadRequestException extends RuntimeException {
//    
//    /**
//	 * 
//	 */
//	private static final long serialVersionUID = 1L;
//
//	public BadRequestException(String message) {
//        super(message);
//    }
//    
//    public BadRequestException(String message, Throwable cause) {
//        super(message, cause);
//    }
//}

///**
// * Exception thrown when unauthorized access is attempted
// */
//@ResponseStatus(value = HttpStatus.UNAUTHORIZED)
//public class UnauthorizedException extends RuntimeException {
//    
//    /**
//	 * 
//	 */
//	private static final long serialVersionUID = 1L;
//
//	public UnauthorizedException(String message) {
//        super(message);
//    }
//    
//    public UnauthorizedException(String message, Throwable cause) {
//        super(message, cause);
//    }
//}
//
///**
// * Exception thrown when access is forbidden
// */
//@ResponseStatus(value = HttpStatus.FORBIDDEN)
//public class ForbiddenException extends RuntimeException {
//    
//    public ForbiddenException(String message) {
//        super(message);
//    }
//    
//    public ForbiddenException(String message, Throwable cause) {
//        super(message, cause);
//    }
//}
//
///**
// * Exception thrown when a resource already exists
// */
//@ResponseStatus(value = HttpStatus.CONFLICT)
//public class ResourceAlreadyExistsException extends RuntimeException {
//    
//    private String resourceName;
//    private String fieldName;
//    private Object fieldValue;
//    
//    public ResourceAlreadyExistsException(String message) {
//        super(message);
//    }
//    
//    public ResourceAlreadyExistsException(String resourceName, String fieldName, Object fieldValue) {
//        super(String.format("%s already exists with %s : '%s'", resourceName, fieldName, fieldValue));
//        this.resourceName = resourceName;
//        this.fieldName = fieldName;
//        this.fieldValue = fieldValue;
//    }
//    
//    public ResourceAlreadyExistsException(String message, Throwable cause) {
//        super(message, cause);
//    }
//    
//    public String getResourceName() {
//        return resourceName;
//    }
//    
//    public String getFieldName() {
//        return fieldName;
//    }
//    
//    public Object getFieldValue() {
//        return fieldValue;
//    }
//}
//
///**
// * Exception thrown when payment processing fails
// */
//@ResponseStatus(value = HttpStatus.PAYMENT_REQUIRED)
//public class PaymentException extends RuntimeException {
//    
//    /**
//	 * 
//	 */
//
//	private String transactionId;
//    private String paymentMethod;
//    
//    public PaymentException(String message) {
//        super(message);
//    }
//    
//    public PaymentException(String message, String transactionId, String paymentMethod) {
//        super(message);
//        this.transactionId = transactionId;
//        this.paymentMethod = paymentMethod;
//    }
//    
//    public PaymentException(String message, Throwable cause) {
//        super(message, cause);
//    }
//    
//    public String getTransactionId() {
//        return transactionId;
//    }
//    
//    public String getPaymentMethod() {
//        return paymentMethod;
//    }
//}
//
///**
// * Exception thrown when validation fails
// */
//@ResponseStatus(value = HttpStatus.UNPROCESSABLE_ENTITY)
//public class ValidationException extends RuntimeException {
//    
//    private String field;
//    private Object rejectedValue;
//    
//    public ValidationException(String message) {
//        super(message);
//    }
//    
//    public ValidationException(String message, String field, Object rejectedValue) {
//        super(message);
//        this.field = field;
//        this.rejectedValue = rejectedValue;
//    }
//    
//    public ValidationException(String message, Throwable cause) {
//        super(message, cause);
//    }
//    
//    public String getField() {
//        return field;
//    }
//    
//    public Object getRejectedValue() {
//        return rejectedValue;
//    }
//}
//
///**
// * Exception thrown when business logic validation fails
// */
//@ResponseStatus(value = HttpStatus.UNPROCESSABLE_ENTITY)
//public class BusinessLogicException extends RuntimeException {
//    
//    private String errorCode;
//    
//    public BusinessLogicException(String message) {
//        super(message);
//    }
//    
//    public BusinessLogicException(String message, String errorCode) {
//        super(message);
//        this.errorCode = errorCode;
//    }
//    
//    public BusinessLogicException(String message, Throwable cause) {
//        super(message, cause);
//    }
//    
//    public String getErrorCode() {
//        return errorCode;
//    }
//}
//
///**
// * Exception thrown when external service fails
// */
//@ResponseStatus(value = HttpStatus.SERVICE_UNAVAILABLE)
//public class ExternalServiceException extends RuntimeException {
//    
//    private String serviceName;
//    
//    public ExternalServiceException(String message) {
//        super(message);
//    }
//    
//    public ExternalServiceException(String message, String serviceName) {
//        super(message);
//        this.serviceName = serviceName;
//    }
//    
//    public ExternalServiceException(String message, Throwable cause) {
//        super(message, cause);
//    }
//    
//    public String getServiceName() {
//        return serviceName;
//    }
//}
