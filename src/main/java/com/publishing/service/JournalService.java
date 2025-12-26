package com.publishing.service;

import com.publishing.model.Journal;
import com.publishing.repository.JournalRepository;

import java.util.List;
import java.util.Optional;

public class JournalService {
    private final JournalRepository journalRepository;

    public JournalService(JournalRepository journalRepository) {
        this.journalRepository = journalRepository;
    }

    public Optional<Journal> findById(Long id) {
        return journalRepository.findById(id);
    }

    public List<Journal> findAll() {
        return journalRepository.findAll();
    }

    public Journal save(Journal journal) {
        return journalRepository.save(journal);
    }

    public void update(Journal journal) {
        journalRepository.update(journal);
    }

    public void delete(Long id) {
        journalRepository.delete(id);
    }

    public List<Journal> search(String query) {
        return journalRepository.search(query);
    }
}