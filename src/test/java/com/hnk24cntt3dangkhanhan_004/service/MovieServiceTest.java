package com.hnk24cntt3dangkhanhan_004.service;

import com.hnk24cntt3dangkhanhan_004.dto.MoviePatchRequest;
import com.hnk24cntt3dangkhanhan_004.dto.MovieRequest;
import com.hnk24cntt3dangkhanhan_004.dto.MovieResponse;
import com.hnk24cntt3dangkhanhan_004.entity.Genre;
import com.hnk24cntt3dangkhanhan_004.entity.Movie;
import com.hnk24cntt3dangkhanhan_004.exception.MovieNotFoundException;
import com.hnk24cntt3dangkhanhan_004.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieServiceImpl movieService;

    @Test
    void createMovie_success() {
        MovieRequest request = new MovieRequest(" Inception ", " Christopher Nolan ", 148, "SCI_FI");
        when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> {
            Movie movie = invocation.getArgument(0);
            movie.setId(1L);
            return movie;
        });

        MovieResponse result = movieService.createMovie(request);

        ArgumentCaptor<Movie> movieCaptor = ArgumentCaptor.forClass(Movie.class);
        verify(movieRepository).save(movieCaptor.capture());
        Movie savedMovie = movieCaptor.getValue();
        assertThat(savedMovie.getTitle()).isEqualTo("Inception");
        assertThat(savedMovie.getDirector()).isEqualTo("Christopher Nolan");
        assertThat(savedMovie.getGenre()).isEqualTo(Genre.SCIENCE_FICTION);
        assertThat(savedMovie.isDeleted()).isFalse();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.genre()).isEqualTo(Genre.SCIENCE_FICTION);
    }

    @Test
    void getMovies_searchesActiveMoviesWithPagination() {
        Pageable pageable = PageRequest.of(0, 10);
        Movie movie = new Movie(1L, "The Matrix", "Wachowskis", 136, Genre.ACTION, false);
        when(movieRepository.findActiveMovies("matrix", Genre.ACTION, pageable))
                .thenReturn(new PageImpl<>(List.of(movie), pageable, 1));

        Page<MovieResponse> result = movieService.getMovies(" matrix ", "ACTION", pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).title()).isEqualTo("The Matrix");
        verify(movieRepository).findActiveMovies("matrix", Genre.ACTION, pageable);
    }

    @Test
    void patchMovie_updatesOnlyProvidedFields() {
        Movie movie = new Movie(1L, "Old Title", "Old Director", 90, Genre.HORROR, false);
        MoviePatchRequest request = new MoviePatchRequest(null, " New Director ", 120, null);
        when(movieRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(movie));
        when(movieRepository.save(movie)).thenReturn(movie);

        MovieResponse result = movieService.patchMovie(1L, request);

        assertThat(result.title()).isEqualTo("Old Title");
        assertThat(result.director()).isEqualTo("New Director");
        assertThat(result.durationMinutes()).isEqualTo(120);
        assertThat(result.genre()).isEqualTo(Genre.HORROR);
    }

    @Test
    void updateMovie_notFound() {
        MovieRequest request = new MovieRequest("Missing", "Unknown", 100, "ACTION");
        when(movieRepository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movieService.updateMovie(99L, request))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie not found with id: 99");
        verify(movieRepository, never()).save(any(Movie.class));
    }

    @Test
    void deleteMovie_softDeletesMovie() {
        Movie movie = new Movie(1L, "Movie", "Director", 100, Genre.COMEDY, false);
        when(movieRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(movie));

        movieService.deleteMovie(1L);

        assertThat(movie.isDeleted()).isTrue();
        verify(movieRepository).save(movie);
    }
}
