package com.rs.Learnin_Management_System.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidVideoFileValidator.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidVideoFile {
    String message() default "Invalid video file";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
