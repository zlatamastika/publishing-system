package com.publishing.controller;

import com.publishing.MainApp;
import com.publishing.service.AuthorService;
import com.publishing.service.EditorService;
import com.publishing.service.JournalService;
import com.publishing.service.ManuscriptService;
import com.publishing.service.ReviewerService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainDashboardController {

    @FXML private Label authorsCountLabel;
    @FXML private Label manuscriptsCountLabel;
    @FXML private Label editorsCountLabel;
    @FXML private Label reviewersCountLabel;
    @FXML private Label publishedCountLabel;
    @FXML private Label journalsCountLabel; // ← новое

    private AuthorService authorService;
    private ManuscriptService manuscriptService;
    private EditorService editorService;
    private ReviewerService reviewerService;
    private JournalService journalService; // ← новое

    @FXML
    public void initialize() {
        MainApp app = MainApp.instance;
        if (app != null) {
            this.authorService = app.getAuthorService();
            this.manuscriptService = app.getManuscriptService();
            this.editorService = app.getEditorService();
            this.reviewerService = app.getReviewerService();
            this.journalService = app.getJournalService(); // ← новое
            updateStats();
        }
    }

    private void updateStats() {
        try {
            int authors = authorService.findAll().size();
            int manuscripts = manuscriptService.findAll().size();
            int editors = editorService.findAll().size();
            int reviewers = reviewerService.findAll().size();
            int journals = journalService.findAll().size();
            long published = manuscriptService.findAll().stream()
                    .filter(m -> "PUBLISHED".equals(m.getStatus()))
                    .count();

            long accepted = manuscriptService.findAll().stream()
                    .filter(m -> "ACCEPTED".equals(m.getStatus()))
                    .count();

            authorsCountLabel.setText(authors + " авторов");
            manuscriptsCountLabel.setText(manuscripts + " рукописей");
            editorsCountLabel.setText(editors + " редакторов");
            reviewersCountLabel.setText(reviewers + " рецензентов");
            journalsCountLabel.setText(journals + " журналов");
            publishedCountLabel.setText(published + " принято");

            publishedCountLabel.setText(accepted + " принято");
        } catch (Exception e) {
            authorsCountLabel.setText("Ошибка");
            manuscriptsCountLabel.setText("загрузки");
            editorsCountLabel.setText("данных");
            reviewersCountLabel.setText("ошибка");
            journalsCountLabel.setText("ошибка"); // ← новое
            publishedCountLabel.setText("ошибка");
        }
    }

    @FXML
    private void goToAuthors() {
        MainApp.instance.showView("/views/authors-view.fxml");
    }

    @FXML
    private void goToManuscripts() {
        MainApp.instance.showView("/views/manuscripts-view.fxml");
    }

    @FXML
    private void goToEditors() {
        MainApp.instance.showView("/views/editors-view.fxml");
    }

    @FXML
    private void goToReviewers() {
        MainApp.instance.showView("/views/reviewers-view.fxml");
    }

    @FXML
    private void goToAnalytics() {
        MainApp.instance.showView("/views/analytics-view.fxml");
    }

    @FXML
    private void goToJournals() { // ← новое
        MainApp.instance.showView("/views/journals-view.fxml");
    }
}