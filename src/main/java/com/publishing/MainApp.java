package com.publishing;

import com.publishing.controller.MainDashboardController;
import com.publishing.repository.*;
import com.publishing.service.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class MainApp extends Application {

    public static MainApp instance;

    private static final String DATA_DIR = "data";
    private static final String AUTHORS_FILE = DATA_DIR + "/authors.json";
    private static final String MANUSCRIPTS_FILE = DATA_DIR + "/manuscripts.json";
    private static final String EDITORS_FILE = DATA_DIR + "/editors.json";
    private static final String JOURNALS_FILE = DATA_DIR + "/journals.json";
    private static final String REVIEWS_FILE = DATA_DIR + "/reviews.json";
    private static final String REVIEWERS_FILE = DATA_DIR + "/reviewers.json";
    private static final String ISSUES_FILE = DATA_DIR + "/issues.json";
    private static final String PUBLICATIONS_FILE = DATA_DIR + "/publications.json";

    private AuthorService authorService;
    private ManuscriptService manuscriptService;
    private EditorService editorService;
    private JournalService journalService;
    private ReviewService reviewService;
    private ReviewerService reviewerService;
    private IssueService issueService;
    private PublicationService publicationService;
    private AnalyticsService analyticsService;

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) throws IOException {
        instance = this;
        this.primaryStage = primaryStage;

        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        // Репозитории
        AuthorRepository authorRepository = new AuthorRepository(AUTHORS_FILE);
        ManuscriptRepository manuscriptRepository = new ManuscriptRepository(MANUSCRIPTS_FILE);
        EditorRepository editorRepository = new EditorRepository(EDITORS_FILE);
        JournalRepository journalRepository = new JournalRepository(JOURNALS_FILE);
        ReviewRepository reviewRepository = new ReviewRepository(REVIEWS_FILE);
        ReviewerRepository reviewerRepository = new ReviewerRepository(REVIEWERS_FILE);
        IssueRepository issueRepository = new IssueRepository(ISSUES_FILE);
        PublicationRepository publicationRepository = new PublicationRepository(PUBLICATIONS_FILE);

        // Сервисы
        this.authorService = new AuthorService(authorRepository);
        this.manuscriptService = new ManuscriptService(manuscriptRepository);
        this.editorService = new EditorService(editorRepository);
        this.journalService = new JournalService(journalRepository);
        this.reviewService = new ReviewService(reviewRepository);
        this.reviewerService = new ReviewerService(reviewerRepository);
        this.issueService = new IssueService(issueRepository);
        this.publicationService = new PublicationService(publicationRepository);
        this.analyticsService = new AnalyticsService(
                manuscriptService, authorService,
                editorService, journalService,
                reviewService, reviewerService
        );

        showDashboard(); // Открываем главную панель с карточками
    }

    public void showDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/views/main-dashboard.fxml"));
            // НЕ устанавливаем setControllerFactory — FXML сам создаст MainDashboardController()
            BorderPane pane = loader.load();
            Scene scene = new Scene(pane, 1200, 600);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Система управления редакционным процессом");
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void showView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlPath));
            BorderPane pane = loader.load();
            Scene scene = new Scene(pane, 1400, 650);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Геттеры для контроллеров
    public AuthorService getAuthorService() { return authorService; }
    public ManuscriptService getManuscriptService() { return manuscriptService; }
    public EditorService getEditorService() { return editorService; }
    public JournalService getJournalService() { return journalService; }
    public ReviewService getReviewService() { return reviewService; }
    public ReviewerService getReviewerService() { return reviewerService; }
    public IssueService getIssueService() { return issueService; }
    public PublicationService getPublicationService() { return publicationService; }
    public AnalyticsService getAnalyticsService() { return analyticsService; }

    public static void main(String[] args) {
        launch(args);
    }
}