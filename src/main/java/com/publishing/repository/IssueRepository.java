package com.publishing.repository;

import com.publishing.model.Issue;

public class IssueRepository extends JsonRepository<Issue> {

    public IssueRepository(String filePath) {
        super(filePath, Issue.class);
    }
}