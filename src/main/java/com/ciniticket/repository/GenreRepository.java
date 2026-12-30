package com.ciniticket.repository;

import com.ciniticket.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GenreRepository extends JpaRepository<Genre, Long> {
    Optional<Genre> findByGenreNameIgnoreCase(String genreName);

    @Query("SELECT CASE WHEN COUNT(g) > 0 THEN true ELSE false END FROM Genre g WHERE LOWER(g.genreName) = LOWER(:genreName)")
    boolean existsByGenreNameIgnoreCase(@Param("genreName") String genreName);
}
