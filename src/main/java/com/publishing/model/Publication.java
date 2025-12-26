package com.publishing.model;

import java.time.LocalDate;

public class Publication {
    private Long publicationId;
    private Long manuscriptId;
    private Long issueId;
    private Long journalId;
    private LocalDate publicationDate;
    private int pageCount;
    private double feePaid; // гонорар, выплаченный автору

    public Publication() {}

    public Publication(Long publicationId, Long manuscriptId, Long issueId,
                       Long journalId, LocalDate publicationDate,
                       int pageCount, double feePaid) {
        this.publicationId = publicationId;
        this.manuscriptId = manuscriptId;
        this.issueId = issueId;
        this.journalId = journalId;
        this.publicationDate = publicationDate;
        this.pageCount = pageCount;
        this.feePaid = feePaid;
    }

    public Long getPublicationId() { return publicationId; }
    public void setPublicationId(Long publicationId) { this.publicationId = publicationId; }

    public Long getManuscriptId() { return manuscriptId; }
    public void setManuscriptId(Long manuscriptId) { this.manuscriptId = manuscriptId; }

    public Long getIssueId() { return issueId; }
    public void setIssueId(Long issueId) { this.issueId = issueId; }

    public Long getJournalId() { return journalId; }
    public void setJournalId(Long journalId) { this.journalId = journalId; }

    public LocalDate getPublicationDate() { return publicationDate; }
    public void setPublicationDate(LocalDate publicationDate) { this.publicationDate = publicationDate; }

    public int getPageCount() { return pageCount; }
    public void setPageCount(int pageCount) { this.pageCount = pageCount; }

    public double getFeePaid() { return feePaid; }
    public void setFeePaid(double feePaid) { this.feePaid = feePaid; }
}