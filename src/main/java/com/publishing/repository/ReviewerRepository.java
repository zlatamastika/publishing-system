package com.publishing.repository;

import com.publishing.model.Reviewer;

public class ReviewerRepository extends JsonRepository<Reviewer> {

    public ReviewerRepository(String filePath) {
        super(filePath, Reviewer.class);
    }
}