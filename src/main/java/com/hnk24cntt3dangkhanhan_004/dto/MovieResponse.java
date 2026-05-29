package com.hnk24cntt3dangkhanhan_004.dto;

import com.hnk24cntt3dangkhanhan_004.entity.Genre;

public record MovieResponse(
        Long id,
        String title,
        String director,
        Integer durationMinutes,
        Genre genre,
        boolean isDeleted
) {
}
