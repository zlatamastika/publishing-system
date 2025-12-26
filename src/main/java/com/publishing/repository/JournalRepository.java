package com.publishing.repository;

import com.publishing.model.Journal;

public class JournalRepository extends JsonRepository<Journal> {

    public JournalRepository(String filePath) {
        super(filePath, Journal.class);
    }
}