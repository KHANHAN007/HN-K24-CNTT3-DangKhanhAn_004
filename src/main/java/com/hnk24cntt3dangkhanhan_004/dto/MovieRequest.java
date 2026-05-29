package com.hnk24cntt3dangkhanhan_004.dto;

import com.hnk24cntt3dangkhanhan_004.validation.ValidGenre;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MovieRequest(
        @NotBlank(message = "Title is required")
        String title,

        @NotBlank(message = "Director is required")
        String director,

        @NotNull(message = "Duration minutes is required")
        @Positive(message = "Duration minutes must be greater than 0")
        Integer durationMinutes,

        @NotBlank(message = "Genre is required")
        @ValidGenre
        String genre
) {
}
