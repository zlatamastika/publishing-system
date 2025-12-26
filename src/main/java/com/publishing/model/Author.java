package com.publishing.model;

public class Author {
    private Long authorId;
    private String firstName;
    private String lastName;
    private String email;
    private String affiliation;
    private int hIndex;

    public Author() {}

    public Author(Long authorId, String firstName, String lastName, String email, String affiliation, int hIndex) {
        this.authorId = authorId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.affiliation = affiliation;
        this.hIndex = hIndex;
    }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAffiliation() { return affiliation; }
    public void setAffiliation(String affiliation) { this.affiliation = affiliation; }

    public int getHIndex() { return hIndex; }
    public void setHIndex(int hIndex) { this.hIndex = hIndex; }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}