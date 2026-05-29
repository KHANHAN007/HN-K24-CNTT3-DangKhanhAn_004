package com.hnk24cntt3dangkhanhan_004.service;

import com.hnk24cntt3dangkhanhan_004.dto.MoviePatchRequest;
import com.hnk24cntt3dangkhanhan_004.dto.MovieRequest;
import com.hnk24cntt3dangkhanhan_004.dto.MovieResponse;
import com.hnk24cntt3dangkhanhan_004.entity.Genre;
import com.hnk24cntt3dangkhanhan_004.entity.Movie;
import com.hnk24cntt3dangkhanhan_004.exception.InvalidGenreException;
import com.hnk24cntt3dangkhanhan_004.exception.MovieNotFoundException;
import com.hnk24cntt3dangkhanhan_004.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;

    @Override
    public Page<MovieResponse> getMovies(String keyword, String genre, Pageable pageable) {
        return movieRepository.findActiveMovies(normalizeKeyword(keyword), parseOptionalGenre(genre), pageable)
                .map(this::toResponse);
    }

    @Override
    public MovieResponse getMovieById(Long id) {
        return toResponse(findActiveMovieOrThrow(id));
    }

    @Override
    public MovieResponse createMovie(MovieRequest request) {
        Movie movie = new Movie();
        movie.setTitle(request.title().trim());
        movie.setDirector(request.director().trim());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setGenre(parseGenre(request.genre()));
        movie.setDeleted(false);
        return toResponse(movieRepository.save(movie));
    }

    @Override
    @Transactional
    public MovieResponse updateMovie(Long id, MovieRequest request) {
        Movie movie = findActiveMovieOrThrow(id);
        movie.setTitle(request.title().trim());
        movie.setDirector(request.director().trim());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setGenre(parseGenre(request.genre()));
        return toResponse(movieRepository.save(movie));
    }

    @Override
    @Transactional
    public MovieResponse patchMovie(Long id, MoviePatchRequest request) {
        Movie movie = findActiveMovieOrThrow(id);

        if (request.title() != null) {
            movie.setTitle(request.title().trim());
        }
        if (request.director() != null) {
            movie.setDirector(request.director().trim());
        }
        if (request.durationMinutes() != null) {
            movie.setDurationMinutes(request.durationMinutes());
        }
        if (request.genre() != null) {
            movie.setGenre(parseGenre(request.genre()));
        }

        return toResponse(movieRepository.save(movie));
    }

    @Override
    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = findActiveMovieOrThrow(id);
        movie.setDeleted(true);
        movieRepository.save(movie);
    }

    private Movie findActiveMovieOrThrow(Long id) {
        return movieRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    private Genre parseGenre(String genre) {
        return Genre.from(genre)
                .orElseThrow(() -> new InvalidGenreException(genre));
    }

    private Genre parseOptionalGenre(String genre) {
        if (genre == null || genre.isBlank()) {
            return null;
        }
        return parseGenre(genre);
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim();
    }

    private MovieResponse toResponse(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getDurationMinutes(),
                movie.getGenre(),
                movie.isDeleted());
    }
}
