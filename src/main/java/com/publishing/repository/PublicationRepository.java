package com.publishing.repository;

import com.publishing.model.Publication;

public class PublicationRepository extends JsonRepository<Publication> {

    public PublicationRepository(String filePath) {
        super(filePath, Publication.class);
    }
}