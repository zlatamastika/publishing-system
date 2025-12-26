package com.publishing.model;

import java.time.LocalDate;
import java.util.List;

public class Issue {
    private Long issueId;
    private Long journalId;
    private int volume;
    private int number;
    private LocalDate publicationDate;
    private List<Long> manuscriptIds; // ID рукописей, включённых в выпуск

    public Issue() {}

    public Issue(Long issueId, Long journalId, int volume, int number,
                 LocalDate publicationDate, List<Long> manuscriptIds) {
        this.issueId = issueId;
        this.journalId = journalId;
        this.volume = volume;
        this.number = number;
        this.publicationDate = publicationDate;
        this.manuscriptIds = manuscriptIds;
    }

    public Long getIssueId() { return issueId; }
    public void setIssueId(Long issueId) { this.issueId = issueId; }

    public Long getJournalId() { return journalId; }
    public void setJournalId(Long journalId) { this.journalId = journalId; }

    public int getVolume() { return volume; }
    public void setVolume(int volume) { this.volume = volume; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public LocalDate getPublicationDate() { return publicationDate; }
    public void setPublicationDate(LocalDate publicationDate) { this.publicationDate = publicationDate; }

    public List<Long> getManuscriptIds() { return manuscriptIds; }
    public void setManuscriptIds(List<Long> manuscriptIds) { this.manuscriptIds = manuscriptIds; }
}