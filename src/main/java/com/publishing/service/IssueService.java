package com.publishing.service;

import com.publishing.model.Issue;
import com.publishing.repository.IssueRepository;

import java.util.List;
import java.util.Optional;

public class IssueService {
    private final IssueRepository issueRepository;

    public IssueService(IssueRepository issueRepository) {
        this.issueRepository = issueRepository;
    }

    public Optional<Issue> findById(Long id) {
        return issueRepository.findById(id);
    }

    public List<Issue> findAll() {
        return issueRepository.findAll();
    }

    public Issue save(Issue issue) {
        return issueRepository.save(issue);
    }

    public void update(Issue issue) {
        issueRepository.update(issue);
    }

    public void delete(Long id) {
        issueRepository.delete(id);
    }

    public List<Issue> search(String query) {
        return issueRepository.search(query);
    }
}