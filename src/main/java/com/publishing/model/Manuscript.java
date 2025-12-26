package com.publishing.model;

import java.time.LocalDate;
import java.util.List;

public class Manuscript {
    private Long manuscriptId;
    private String title;
    private Long authorId;
    private LocalDate submissionDate;
    private int wordCount;
    private String status; // "SUBMITTED", "UNDER_REVIEW", "ACCEPTED", "REJECTED"
    private String subjectArea;
    private Long editorId; // ← новое поле

    public Manuscript() {}

    public Manuscript(Long manuscriptId, String title, Long authorId,
                      LocalDate submissionDate, int wordCount,
                      String status, String subjectArea) {
        this.manuscriptId = manuscriptId;
        this.title = title;
        this.authorId = authorId;
        this.submissionDate = submissionDate;
        this.wordCount = wordCount;
        this.status = status;
        this.subjectArea = subjectArea;
        this.editorId = null; // по умолчанию
    }
    @Override
    public String toString() {
        return title != null ? title : "Рукопись без названия";
    }

    // Getters & Setters
    public Long getManuscriptId() { return manuscriptId; }
    public void setManuscriptId(Long manuscriptId) { this.manuscriptId = manuscriptId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public LocalDate getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDate submissionDate) { this.submissionDate = submissionDate; }

    public int getWordCount() { return wordCount; }
    public void setWordCount(int wordCount) { this.wordCount = wordCount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSubjectArea() { return subjectArea; }
    public void setSubjectArea(String subjectArea) { this.subjectArea = subjectArea; }

    public Long getEditorId() { return editorId; }
    public void setEditorId(Long editorId) { this.editorId = editorId; }

    public long getProcessingDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(submissionDate, LocalDate.now());
    }

    public boolean isUnderReviewOver30Days() {
        return "UNDER_REVIEW".equals(status) && getProcessingDays() > 30;
    }
}