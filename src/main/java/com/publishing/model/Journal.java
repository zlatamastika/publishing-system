package com.publishing.model;

public class Journal {
    private Long journalId;
    private String name;
    private double impactFactor;
    private String publicationFrequency;

    public Journal() {}

    public Journal(Long journalId, String name, double impactFactor, String publicationFrequency) {
        this.journalId = journalId;
        this.name = name;
        this.impactFactor = impactFactor;
        this.publicationFrequency = publicationFrequency;
    }

    public Long getJournalId() { return journalId; }
    public void setJournalId(Long journalId) { this.journalId = journalId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getImpactFactor() { return impactFactor; }
    public void setImpactFactor(double impactFactor) { this.impactFactor = impactFactor; }

    public String getPublicationFrequency() { return publicationFrequency; }
    public void setPublicationFrequency(String publicationFrequency) { this.publicationFrequency = publicationFrequency; }
}