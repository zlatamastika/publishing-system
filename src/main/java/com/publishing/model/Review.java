package com.publishing.model;

import java.time.LocalDate;

public class Review {
    private Long reviewId;
    private Long manuscriptId;
    private Long reviewerId;
    private Long editorId; // можно оставить null, если не используется
    private int score;
    private String comments;
    private String recommendation; // "ACCEPT", "MINOR_REVISION", "MAJOR_REVISION", "REJECT"
    private LocalDate reviewDate;

    public Review() {}

    public Review(Long reviewId, Long manuscriptId, Long reviewerId,
                  Long editorId, int score, String comments,
                  String recommendation, LocalDate reviewDate) {
        this.reviewId = reviewId;
        this.manuscriptId = manuscriptId;
        this.reviewerId = reviewerId;
        this.editorId = editorId;
        this.score = score;
        this.comments = comments;
        this.recommendation = recommendation;
        this.reviewDate = reviewDate;
    }

    // Getters & Setters
    public Long getReviewId() { return reviewId; }
    public void setReviewId(Long reviewId) { this.reviewId = reviewId; }

    public Long getManuscriptId() { return manuscriptId; }
    public void setManuscriptId(Long manuscriptId) { this.manuscriptId = manuscriptId; }

    public Long getReviewerId() { return reviewerId; }
    public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }

    public Long getEditorId() { return editorId; }
    public void setEditorId(Long editorId) { this.editorId = editorId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

    public LocalDate getReviewDate() { return reviewDate; }
    public void setReviewDate(LocalDate reviewDate) { this.reviewDate = reviewDate; }

    @Override
    public String toString() {
        return "Рецензия на рукопись #" + manuscriptId + " от рецензента #" + reviewerId;
    }

}