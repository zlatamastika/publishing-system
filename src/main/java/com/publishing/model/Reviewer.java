package com.publishing.model;

import java.util.List;

public class Reviewer {
    private Long reviewerId;
    private String firstName;
    private String lastName;
    private String email;
    private List<String> expertiseAreas;
    private double averageReviewScore;

    public Reviewer() {}

    public Reviewer(Long reviewerId, String firstName, String lastName,
                    String email, List<String> expertiseAreas, double averageReviewScore) {
        this.reviewerId = reviewerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.expertiseAreas = expertiseAreas;
        this.averageReviewScore = averageReviewScore;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }

    public Long getReviewerId() { return reviewerId; }
    public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public List<String> getExpertiseAreas() { return expertiseAreas; }
    public void setExpertiseAreas(List<String> expertiseAreas) { this.expertiseAreas = expertiseAreas; }

    public double getAverageReviewScore() { return averageReviewScore; }
    public void setAverageReviewScore(double averageReviewScore) { this.averageReviewScore = averageReviewScore; }
}