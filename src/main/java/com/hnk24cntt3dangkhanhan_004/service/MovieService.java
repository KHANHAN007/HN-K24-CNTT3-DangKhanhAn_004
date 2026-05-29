package com.hnk24cntt3dangkhanhan_004.service;

import com.hnk24cntt3dangkhanhan_004.dto.MoviePatchRequest;
import com.hnk24cntt3dangkhanhan_004.dto.MovieRequest;
import com.hnk24cntt3dangkhanhan_004.dto.MovieResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MovieService {
    Page<MovieResponse> getMovies(String keyword, String genre, Pageable pageable);

    MovieResponse getMovieById(Long id);

    MovieResponse createMovie(MovieRequest request);

    MovieResponse updateMovie(Long id, MovieRequest request);

    MovieResponse patchMovie(Long id, MoviePatchRequest request);

    void deleteMovie(Long id);
}
