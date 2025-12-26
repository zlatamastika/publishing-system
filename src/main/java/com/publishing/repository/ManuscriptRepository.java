package com.publishing.repository;

import com.publishing.model.Manuscript;

public class ManuscriptRepository extends JsonRepository<Manuscript> {

    public ManuscriptRepository(String filePath) {
        super(filePath, Manuscript.class);
    }
}