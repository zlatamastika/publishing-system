package com.publishing.service;

import com.publishing.model.Reviewer;
import com.publishing.repository.ReviewerRepository;

import java.util.List;
import java.util.Optional;

public class ReviewerService {
    private final ReviewerRepository reviewerRepository;

    public ReviewerService(ReviewerRepository reviewerRepository) {
        this.reviewerRepository = reviewerRepository;
    }

    public Optional<Reviewer> findById(Long id) {
        return reviewerRepository.findById(id);
    }

    public List<Reviewer> findAll() {
        return reviewerRepository.findAll();
    }

    public Reviewer save(Reviewer reviewer) {
        return reviewerRepository.save(reviewer);
    }

    public void update(Reviewer reviewer) {
        reviewerRepository.update(reviewer);
    }

    public void delete(Long id) {
        reviewerRepository.delete(id);
    }

    public List<Reviewer> search(String query) {
        return reviewerRepository.search(query);
    }
}