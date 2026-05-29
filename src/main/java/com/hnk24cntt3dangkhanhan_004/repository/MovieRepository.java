package com.hnk24cntt3dangkhanhan_004.repository;

import com.hnk24cntt3dangkhanhan_004.entity.Genre;
import com.hnk24cntt3dangkhanhan_004.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    Optional<Movie> findByIdAndDeletedFalse(Long id);

    @Query("""
            select m from Movie m
            where m.deleted = false
              and (:keyword is null
                   or lower(m.title) like lower(concat('%', :keyword, '%'))
                   or lower(m.director) like lower(concat('%', :keyword, '%')))
              and (:genre is null or m.genre = :genre)
            """)
    Page<Movie> findActiveMovies(
            @Param("keyword") String keyword,
            @Param("genre") Genre genre,
            Pageable pageable);
}
