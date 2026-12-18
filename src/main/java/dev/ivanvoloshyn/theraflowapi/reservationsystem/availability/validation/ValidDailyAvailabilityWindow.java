package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = DailyAvailabilityWindowValidator.class)
@Target({ElementType.TYPE,ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDailyAvailabilityWindow {
    String message() default "Time windows must be valid and must not overlap";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
