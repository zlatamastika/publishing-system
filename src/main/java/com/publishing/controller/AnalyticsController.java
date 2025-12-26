package com.publishing.controller;

import com.publishing.MainApp;
import com.publishing.model.Manuscript;
import com.publishing.service.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalyticsController {

    @FXML private TextArea resultsArea;
    @FXML private Label totalAuthorsLabel;
    @FXML private Label totalManuscriptsLabel;
    @FXML private Label acceptedLabel;
    @FXML private Label acceptanceRateLabel;
    @FXML private Label avgProcessingLabel;

    private AnalyticsService analyticsService;
    private AuthorService authorService;
    private ManuscriptService manuscriptService;
    private EditorService editorService;
    private ReviewerService reviewerService;
    private ReviewService reviewService;
    private JournalService journalService;

    @FXML
    public void initialize() {
        MainApp app = MainApp.instance;
        if (app != null) {
            this.authorService = app.getAuthorService();
            this.manuscriptService = app.getManuscriptService();
            this.analyticsService = new AnalyticsService(
                    manuscriptService, authorService,
                    app.getEditorService(), app.getJournalService(),
                    app.getReviewService(), app.getReviewerService()
            );
            // Обучаем модель
            analyticsService.trainRegressionModel();
        }
        updateStatistics();
    }

    // === Прогнозы ===

    @FXML
    private void runPredictionAnalysis() {
        List<Manuscript> all = manuscriptService.findAll();
        StringBuilder sb = new StringBuilder("=== ПРОГНОЗ СРОКА ПУБЛИКАЦИИ ===\n\n");
        for (Manuscript m : all) {
            String status = m.getStatus();
            if (!"ACCEPTED".equals(status) && !"REJECTED".equals(status)) {
                double days = analyticsService.predictPublicationTime(m);
                sb.append("• ").append(m.getTitle()).append("\n")
                        .append("  Статус: ").append(status).append("\n")
                        .append("  Прогноз: ").append(String.format("%.1f", days)).append(" дней\n\n");
            }
        }
        if (all.stream().noneMatch(m -> !"ACCEPTED".equals(m.getStatus()) && !"REJECTED".equals(m.getStatus()))) {
            sb.append("Нет рукописей для прогноза.");
        }
        resultsArea.setText(sb.toString());
    }

    @FXML
    private void runRegressionAnalysis() {
        List<Manuscript> all = manuscriptService.findAll();
        StringBuilder sb = new StringBuilder("=== ЛИНЕЙНАЯ РЕГРЕССИЯ ===\n\n");

        // Информация об обучении
        List<Manuscript> published = manuscriptService.findAll().stream()
                .filter(m -> "ACCEPTED".equals(m.getStatus()) || "PUBLISHED".equals(m.getStatus()))
                .collect(Collectors.toList());
        sb.append("Модель обучена на ").append(published.size()).append(" опубликованных работах.\n\n");

        for (Manuscript m : all) {
            String status = m.getStatus();
            if (!"ACCEPTED".equals(status) && !"REJECTED".equals(status)) {
                double days = analyticsService.predictPublicationTimeWithRegression(m);
                sb.append("• ").append(m.getTitle()).append("\n")
                        .append("  Статус: ").append(status).append("\n")
                        .append("  Прогноз: ").append(String.format("%.1f", days)).append(" дней\n\n");
            }
        }
        if (all.stream().noneMatch(m -> !"ACCEPTED".equals(m.getStatus()) && !"REJECTED".equals(m.getStatus()))) {
            sb.append("Нет рукописей для прогноза.");
        }
        resultsArea.setText(sb.toString());
    }

    // === 8 ЗАПРОСОВ ===

    @FXML
    private void runManuscriptsPerAuthor() {
        Map<String, Long> result = analyticsService.countManuscriptsPerAuthor();
        StringBuilder sb = new StringBuilder("=== РУКОПИСИ ПО АВТОРАМ ===\n\n");
        if (result.isEmpty()) {
            sb.append("Нет авторов или рукописей.");
        } else {
            result.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue())
                    .forEach(entry -> sb.append("• ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n"));
        }
        resultsArea.setText(sb.toString());
    }

    @FXML
    private void runOverdueManuscripts() {
        List<Manuscript> result = analyticsService.findOverdueUnderReviewManuscripts();
        StringBuilder sb = new StringBuilder("=== ПРОСРОЧЕННЫЕ РУКОПИСИ (>30 дней) ===\n\n");
        if (result.isEmpty()) {
            sb.append("Нет просроченных рукописей.");
        } else {
            result.forEach(m -> sb.append("• ").append(m.getTitle())
                    .append(" (").append(m.getProcessingDays()).append(" дней)\n"));
        }
        resultsArea.setText(sb.toString());
    }

    @FXML
    private void runAcceptanceBySubject() {
        Map<String, Double> result = analyticsService.calculateAcceptanceRateBySubjectArea();
        StringBuilder sb = new StringBuilder("=== ПРИНЯТИЕ ПО ТЕМАТИКЕ ===\n\n");
        if (result.isEmpty()) {
            sb.append("Нет данных для анализа.");
        } else {
            result.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue())
                    .forEach(entry -> sb.append("• ").append(entry.getKey()).append(": ").append(entry.getValue()).append("%\n"));
        }
        resultsArea.setText(sb.toString());
    }


    @FXML
    private void runAverageReviewScore() {
        Map<String, Double> result = analyticsService.calculateAverageReviewScorePerManuscript();
        StringBuilder sb = new StringBuilder("=== СРЕДНИЙ БАЛЛ РЕЦЕНЗИЙ ===\n\n");
        if (result.isEmpty()) {
            sb.append("Нет рецензий.");
        } else {
            result.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue())
                    .forEach(entry -> sb.append("• ").append(entry.getKey()).append(": ").append(entry.getValue()).append("/5\n"));
        }
        resultsArea.setText(sb.toString());
    }

    @FXML
    private void runTopReviewers() {
        List<com.publishing.model.Reviewer> result = analyticsService.findTopReviewersByAverageScore();
        StringBuilder sb = new StringBuilder("=== ЛУЧШИЕ РЕЦЕНЗЕНТЫ ===\n\n");
        if (result.isEmpty()) {
            sb.append("Нет рецензентов или рецензий.");
        } else {
            for (int i = 0; i < result.size(); i++) {
                var r = result.get(i);
                sb.append(i + 1).append(". ").append(r.getFirstName()).append(" ").append(r.getLastName())
                        .append(" — ").append(String.format("%.1f", r.getAverageReviewScore())).append("\n");
            }
        }
        resultsArea.setText(sb.toString());
    }

    @FXML
    private void runReviewsByRecommendation() {
        Map<String, Long> result = analyticsService.countReviewsByRecommendation();
        StringBuilder sb = new StringBuilder("=== РЕЦЕНЗИИ ПО РЕКОМЕНДАЦИЯМ ===\n\n");
        if (result.isEmpty()) {
            sb.append("Нет рецензий.");
        } else {
            result.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue())
                    .forEach(entry -> sb.append("• ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n"));
        }
        resultsArea.setText(sb.toString());
    }



    // === СТАТИСТИКА ===

    @FXML
    private void updateStatistics() {
        var authors = authorService.findAll();
        var manuscripts = manuscriptService.findAll();

        int totalAuthors = authors.size();
        int totalManuscripts = manuscripts.size();
        long accepted = manuscripts.stream().filter(m -> "ACCEPTED".equals(m.getStatus())).count();

        double acceptanceRate = totalManuscripts > 0 ? (double) accepted / totalManuscripts * 100 : 0.0;

        //  Пересчитываем среднее время только для принятых
        double avgTime = manuscripts.stream()
                .filter(m -> "ACCEPTED".equals(m.getStatus()))
                .mapToLong(Manuscript::getProcessingDays)
                .average()
                .orElse(0.0);

        totalAuthorsLabel.setText("Авторов: " + totalAuthors);
        totalManuscriptsLabel.setText("Рукописей: " + totalManuscripts);
        acceptedLabel.setText("Принято: " + accepted);
        acceptanceRateLabel.setText("Принято, %: " + String.format("%.1f", acceptanceRate));
        avgProcessingLabel.setText("Ср. время обработки: " + String.format("%.1f", avgTime) + " дней");
    }

    @FXML
    private void goBack() {
        MainApp.instance.showDashboard();
    }
}