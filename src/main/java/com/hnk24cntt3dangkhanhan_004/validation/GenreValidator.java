package com.hnk24cntt3dangkhanhan_004.validation;

import com.hnk24cntt3dangkhanhan_004.entity.Genre;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class GenreValidator implements ConstraintValidator<ValidGenre, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return Genre.from(value).isPresent();
    }
}
