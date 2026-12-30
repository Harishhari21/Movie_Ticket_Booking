package com.ciniticket.repository;

import com.ciniticket.entity.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LanguageRepository extends JpaRepository<Language, Long> {
    Optional<Language> findByLanguageNameIgnoreCase(String languageName);

    @Query("SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END FROM Language l WHERE LOWER(l.languageName) = LOWER(:languageName)")
    boolean existsByLanguageNameIgnoreCase(@Param("languageName") String languageName);
}
