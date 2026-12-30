package com.ciniticket.service;

import com.ciniticket.entity.Genre;
import com.ciniticket.entity.Language;

import java.util.List;

public interface MasterDataService {
    List<Genre> getAllGenres();
    Genre createGenre(String genreName);
    List<Language> getAllLanguages();
    Language createLanguage(String languageName);
}
