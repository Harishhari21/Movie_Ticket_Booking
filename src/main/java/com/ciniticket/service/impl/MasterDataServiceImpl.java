package com.ciniticket.service.impl;

import com.ciniticket.entity.Genre;
import com.ciniticket.entity.Language;
import com.ciniticket.repository.GenreRepository;
import com.ciniticket.repository.LanguageRepository;
import com.ciniticket.service.MasterDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MasterDataServiceImpl implements MasterDataService {

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private LanguageRepository languageRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }

    @Override
    public Genre createGenre(String genreName) {
        if (genreName == null || genreName.isBlank()) {
            throw new IllegalArgumentException("Genre name is required.");
        }
        if (genreRepository.existsByGenreNameIgnoreCase(genreName.trim())) {
            throw new IllegalArgumentException("Genre already exists: " + genreName);
        }
        return genreRepository.save(new Genre(genreName.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Language> getAllLanguages() {
        return languageRepository.findAll();
    }

    @Override
    public Language createLanguage(String languageName) {
        if (languageName == null || languageName.isBlank()) {
            throw new IllegalArgumentException("Language name is required.");
        }
        if (languageRepository.existsByLanguageNameIgnoreCase(languageName.trim())) {
            throw new IllegalArgumentException("Language already exists: " + languageName);
        }
        return languageRepository.save(new Language(languageName.trim()));
    }
}
