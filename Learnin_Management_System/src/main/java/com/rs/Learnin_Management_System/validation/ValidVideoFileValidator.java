package com.rs.Learnin_Management_System.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

public class ValidVideoFileValidator implements ConstraintValidator<ValidVideoFile, MultipartFile> {

	private static final long MAX_SIZE = 200 * 1024 * 1024;


    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        if (file == null || file.isEmpty()) return true;

        String contentType = file.getContentType();
        return (contentType != null && (contentType.equals("video/mp4") || contentType.equals("video/webm")))
                && file.getSize() <= MAX_SIZE;
    }
}
