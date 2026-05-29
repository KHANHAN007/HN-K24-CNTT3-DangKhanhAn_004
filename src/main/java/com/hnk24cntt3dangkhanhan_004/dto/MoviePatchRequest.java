package com.hnk24cntt3dangkhanhan_004.dto;

import com.hnk24cntt3dangkhanhan_004.validation.ValidGenre;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record MoviePatchRequest(
        @Pattern(regexp = ".*\\S.*", message = "Title cannot be blank")
        String title,

        @Pattern(regexp = ".*\\S.*", message = "Director cannot be blank")
        String director,

        @Positive(message = "Duration minutes must be greater than 0")
        Integer durationMinutes,

        @Pattern(regexp = ".*\\S.*", message = "Genre cannot be blank")
        @ValidGenre
        String genre
) {
}
