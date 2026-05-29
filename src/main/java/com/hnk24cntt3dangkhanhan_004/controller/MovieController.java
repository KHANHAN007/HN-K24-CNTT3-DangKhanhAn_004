package com.hnk24cntt3dangkhanhan_004.controller;

import com.hnk24cntt3dangkhanhan_004.dto.MoviePatchRequest;
import com.hnk24cntt3dangkhanhan_004.dto.MovieRequest;
import com.hnk24cntt3dangkhanhan_004.dto.MovieResponse;
import com.hnk24cntt3dangkhanhan_004.service.MovieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    public ResponseEntity<Page<MovieResponse>> getMovies(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String genre,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(movieService.getMovies(keyword, genre, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    @PostMapping
    public ResponseEntity<MovieResponse> createMovie(@Valid @RequestBody MovieRequest request) {
        MovieResponse createdMovie = movieService.createMovie(request);
        return ResponseEntity.created(URI.create("/api/movies/" + createdMovie.id()))
                .body(createdMovie);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> updateMovie(
            @PathVariable Long id,
            @Valid @RequestBody MovieRequest request) {
        return ResponseEntity.ok(movieService.updateMovie(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MovieResponse> patchMovie(
            @PathVariable Long id,
            @Valid @RequestBody MoviePatchRequest request) {
        return ResponseEntity.ok(movieService.patchMovie(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
}
