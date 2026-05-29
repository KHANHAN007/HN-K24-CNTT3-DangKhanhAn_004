package com.hnk24cntt3dangkhanhan_004.exception;

import com.hnk24cntt3dangkhanhan_004.entity.Genre;

public class InvalidGenreException extends RuntimeException {
    public InvalidGenreException(String value) {
        super("Genre must be one of: " + Genre.allowedValues());
    }
}
