package com.hnk24cntt3dangkhanhan_004.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = GenreValidator.class)
public @interface ValidGenre {

    String message() default "Genre must be one of: ACTION, COMEDY, HORROR, SCIENCE_FICTION";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
