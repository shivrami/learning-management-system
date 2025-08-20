package com.rs.Learnin_Management_System.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;

public class ImageFileValidator implements ConstraintValidator<ValidImageFile, MultipartFile> {

    private long maxSize;
    private String[] allowedTypes;

    @Override
    public void initialize(ValidImageFile constraintAnnotation) {
        this.maxSize = constraintAnnotation.maxSize();
        this.allowedTypes = constraintAnnotation.allowedTypes();
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        if (file == null || file.isEmpty()) return true; // optional upload is allowed

        if (file.getSize() > maxSize) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("File size must not exceed " + (maxSize / (1024 * 1024)) + "MB")
                   .addConstraintViolation();
            return false;
        }

        if (!Arrays.asList(allowedTypes).contains(file.getContentType())) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Only JPEG, PNG, or WEBP images are allowed")
                   .addConstraintViolation();
            return false;
        }

        return true;
    }
}
