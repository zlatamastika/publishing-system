package com.publishing.repository;

import com.publishing.model.Author;

public class AuthorRepository extends JsonRepository<Author> {

    public AuthorRepository(String filePath) {
        super(filePath, Author.class);
    }
}