package com.publishing.service;

import com.publishing.model.Publication;
import com.publishing.repository.PublicationRepository;

import java.util.List;
import java.util.Optional;

public class PublicationService {
    private final PublicationRepository publicationRepository;

    public PublicationService(PublicationRepository publicationRepository) {
        this.publicationRepository = publicationRepository;
    }

    public Optional<Publication> findById(Long id) {
        return publicationRepository.findById(id);
    }

    public List<Publication> findAll() {
        return publicationRepository.findAll();
    }

    public Publication save(Publication publication) {
        return publicationRepository.save(publication);
    }

    public void update(Publication publication) {
        publicationRepository.update(publication);
    }

    public void delete(Long id) {
        publicationRepository.delete(id);
    }

    public List<Publication> search(String query) {
        return publicationRepository.search(query);
    }
}