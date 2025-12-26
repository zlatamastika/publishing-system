package com.publishing.service;

import com.publishing.model.*;
import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDate;

public class AnalyticsService {

    private final ManuscriptService manuscriptService;
    private final AuthorService authorService;
    private final EditorService editorService;
    private final JournalService journalService;
    private final ReviewService reviewService;
    private final ReviewerService reviewerService;

    private double[] coefficients; // для линейной регрессии

    public AnalyticsService(
            ManuscriptService manuscriptService,
            AuthorService authorService,
            EditorService editorService,
            JournalService journalService,
            ReviewService reviewService,
            ReviewerService reviewerService) {
        this.manuscriptService = manuscriptService;
        this.authorService = authorService;
        this.editorService = editorService;
        this.journalService = journalService;
        this.reviewService = reviewService;
        this.reviewerService = reviewerService;
    }

    // === Прогнозы ===

    public double predictPublicationTime(Manuscript manuscript) {
        double baseTime = 30.0;
        double lengthFactor = Math.max(1.0, manuscript.getWordCount() / 5000.0);
        return Math.min(120.0, baseTime * lengthFactor);
    }

    public double predictPublicationTimeWithRegression(Manuscript manuscript) {
        if (coefficients == null) {
            trainRegressionModel();
        }

        if (coefficients.length == 2) {
            return coefficients[0] + coefficients[1] * manuscript.getWordCount();
        }

        List<String> allSubjects = manuscriptService.findAll().stream()
                .map(Manuscript::getSubjectArea)
                .distinct()
                .collect(Collectors.toList());

        double prediction = coefficients[0]; // intercept
        prediction += coefficients[1] * manuscript.getWordCount(); // word count

        for (int i = 0; i < allSubjects.size(); i++) {
            if (allSubjects.get(i).equals(manuscript.getSubjectArea())) {
                if (2 + i < coefficients.length) {
                    prediction += coefficients[2 + i];
                }
                break;
            }
        }

        return Math.max(1.0, prediction);
    }

    // === 8 ЗАПРОСОВ ===

    public Map<String, Long> countManuscriptsPerAuthor() {
        List<Author> authors = authorService.findAll();
        List<Manuscript> manuscripts = manuscriptService.findAll();

        Map<Long, Long> manuscriptCountByAuthorId = manuscripts.stream()
                .collect(Collectors.groupingBy(
                        Manuscript::getAuthorId,
                        Collectors.counting()
                ));

        return authors.stream()
                .collect(Collectors.toMap(
                        author -> author.getFirstName() + " " + author.getLastName(),
                        author -> manuscriptCountByAuthorId.getOrDefault(author.getAuthorId(), 0L)
                ));
    }

    public List<Manuscript> findOverdueUnderReviewManuscripts() {
        return manuscriptService.findAll().stream()
                .filter(m -> "UNDER_REVIEW".equals(m.getStatus()) && m.getProcessingDays() > 30)
                .collect(Collectors.toList());
    }

    public Map<String, Double> calculateAcceptanceRateBySubjectArea() {
        List<Manuscript> manuscripts = manuscriptService.findAll();

        Map<String, Long> totalByArea = manuscripts.stream()
                .collect(Collectors.groupingBy(Manuscript::getSubjectArea, Collectors.counting()));

        Map<String, Long> acceptedByArea = manuscripts.stream()
                .filter(m -> "ACCEPTED".equals(m.getStatus()))
                .collect(Collectors.groupingBy(Manuscript::getSubjectArea, Collectors.counting()));

        return totalByArea.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> {
                            Long total = entry.getValue();
                            Long accepted = acceptedByArea.getOrDefault(entry.getKey(), 0L);
                            return total > 0 ? Math.round((accepted * 100.0 / total) * 10.0) / 10.0 : 0.0;
                        }
                ));
    }



    public Map<String, Double> calculateAverageReviewScorePerManuscript() {
        List<Review> reviews = reviewService.findAll();
        List<Manuscript> manuscripts = manuscriptService.findAll();

        Map<Long, String> manuscriptTitles = manuscripts.stream()
                .collect(Collectors.toMap(Manuscript::getManuscriptId, Manuscript::getTitle));

        Map<Long, Double> avgScores = reviews.stream()
                .collect(Collectors.groupingBy(
                        Review::getManuscriptId,
                        Collectors.averagingInt(Review::getScore)
                ));

        return avgScores.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> manuscriptTitles.getOrDefault(entry.getKey(), "ID: " + entry.getKey()),
                        entry -> Math.round(entry.getValue() * 10.0) / 10.0
                ));
    }

    public List<Reviewer> findTopReviewersByAverageScore() {
        List<Review> reviews = reviewService.findAll();
        List<Reviewer> reviewers = reviewerService.findAll();

        Map<Long, Double> reviewerAvgFromReviews = reviews.stream()
                .collect(Collectors.groupingBy(
                        Review::getReviewerId,
                        Collectors.averagingDouble(Review::getScore)
                ));

        return reviewers.stream()
                .map(reviewer -> {
                    Double calculated = reviewerAvgFromReviews.get(reviewer.getReviewerId());
                    if (calculated != null) {
                        return new Reviewer(
                                reviewer.getReviewerId(),
                                reviewer.getFirstName(),
                                reviewer.getLastName(),
                                reviewer.getEmail(),
                                reviewer.getExpertiseAreas(),
                                calculated
                        );
                    }
                    return reviewer;
                })
                .sorted((r1, r2) -> Double.compare(r2.getAverageReviewScore(), r1.getAverageReviewScore()))
                .limit(10)
                .collect(Collectors.toList());
    }

    public Map<String, Long> countReviewsByRecommendation() {
        return reviewService.findAll().stream()
                .collect(Collectors.groupingBy(
                        Review::getRecommendation,
                        Collectors.counting()
                ));
    }

    public Map<String, String> findStrictestReviewerPerEditor() {
        List<Editor> editors = editorService.findAll();
        List<Review> reviews = reviewService.findAll();
        List<Reviewer> reviewers = reviewerService.findAll();

        Map<Long, String> reviewerNames = reviewers.stream()
                .collect(Collectors.toMap(Reviewer::getReviewerId, r -> r.getFirstName() + " " + r.getLastName()));

        return editors.stream()
                .filter(Editor::isActive)
                .collect(Collectors.toMap(
                        editor -> editor.getFirstName() + " " + editor.getLastName(),
                        editor -> {
                            List<Review> editorReviews = reviews.stream()
                                    .filter(r -> r.getEditorId() != null && r.getEditorId().equals(editor.getEditorId()))
                                    .collect(Collectors.toList());

                            if (editorReviews.isEmpty()) return "Нет рецензентов";

                            Map<Long, Double> avgScores = editorReviews.stream()
                                    .collect(Collectors.groupingBy(
                                            Review::getReviewerId,
                                            Collectors.averagingInt(Review::getScore)
                                    ));

                            Long strictestId = avgScores.entrySet().stream()
                                    .min(Map.Entry.comparingByValue())
                                    .map(Map.Entry::getKey)
                                    .orElse(null);

                            return reviewerNames.getOrDefault(strictestId, "Неизвестен");
                        }
                ));
    }

    // === Линейная регрессия ===

    public void trainRegressionModel() {
        List<Manuscript> published = manuscriptService.findAll().stream()
                .filter(m -> "ACCEPTED".equals(m.getStatus()) || "PUBLISHED".equals(m.getStatus()))
                .collect(Collectors.toList());

        if (published.isEmpty()) {
            coefficients = new double[]{60.0, 0.005};
            return;
        }

        Set<String> subjects = published.stream()
                .map(Manuscript::getSubjectArea)
                .collect(Collectors.toSet());
        List<String> subjectList = new ArrayList<>(subjects);

        int n = published.size();
        int m = 2 + subjectList.size();

        double[][] X = new double[n][m];
        double[] y = new double[n];

        for (int i = 0; i < n; i++) {
            Manuscript msc = published.get(i);
            X[i][0] = 1.0;
            X[i][1] = msc.getWordCount();

            for (int j = 0; j < subjectList.size(); j++) {
                X[i][2 + j] = subjectList.get(j).equals(msc.getSubjectArea()) ? 1.0 : 0.0;
            }

            y[i] = msc.getProcessingDays();
        }

        coefficients = solveNormalEquation(X, y);
    }

    private double[] solveNormalEquation(double[][] X, double[] y) {
        int n = X.length;
        int m = X[0].length;

        double[][] XtX = new double[m][m];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                for (int k = 0; k < n; k++) {
                    XtX[i][j] += X[k][i] * X[k][j];
                }
            }
        }

        double[] Xty = new double[m];
        for (int i = 0; i < m; i++) {
            for (int k = 0; k < n; k++) {
                Xty[i] += X[k][i] * y[k];
            }
        }

        return solveLinearSystem(XtX, Xty);
    }

    private double[] solveLinearSystem(double[][] A, double[] b) {
        int n = A.length;
        double[][] mat = new double[n][n + 1];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                mat[i][j] = A[i][j];
            }
            mat[i][n] = b[i];
        }

        for (int i = 0; i < n; i++) {
            int maxRow = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(mat[k][i]) > Math.abs(mat[maxRow][i])) {
                    maxRow = k;
                }
            }
            double[] temp = mat[i];
            mat[i] = mat[maxRow];
            mat[maxRow] = temp;

            for (int k = i + 1; k < n; k++) {
                double factor = mat[k][i] / mat[i][i];
                for (int j = i; j <= n; j++) {
                    mat[k][j] -= factor * mat[i][j];
                }
            }
        }

        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            x[i] = mat[i][n];
            for (int j = i + 1; j < n; j++) {
                x[i] -= mat[i][j] * x[j];
            }
            x[i] /= mat[i][i];
        }
        return x;
    }
}