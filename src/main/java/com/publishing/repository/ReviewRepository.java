package com.publishing.repository;

import com.publishing.model.Review;

public class ReviewRepository extends JsonRepository<Review> {

    public ReviewRepository(String filePath) {
        super(filePath, Review.class);
    }
}