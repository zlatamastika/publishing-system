package com.publishing.service;

import com.publishing.model.Author;
import com.publishing.repository.AuthorRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    public List<Author> findAll() {
        return authorRepository.findAll();
    }

    public Optional<Author> findById(Long id) {
        return authorRepository.findById(id);
    }

    public Author save(Author author) {
        return authorRepository.save(author);
    }

    public void update(Author author) {
        authorRepository.update(author);
    }

    public void delete(Long id) {
        authorRepository.delete(id);
    }

    public List<Author> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        String lowerQuery = query.toLowerCase();
        return findAll().stream()
                .filter(author ->
                        author.getFirstName().toLowerCase().contains(lowerQuery) ||
                                author.getLastName().toLowerCase().contains(lowerQuery) ||
                                author.getEmail().toLowerCase().contains(lowerQuery)
                )
                .collect(Collectors.toList());
    }
}