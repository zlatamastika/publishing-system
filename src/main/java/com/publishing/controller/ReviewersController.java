package com.publishing.controller;

import com.publishing.MainApp;
import com.publishing.model.Review;
import com.publishing.model.Reviewer;
import com.publishing.model.Manuscript;
import com.publishing.service.ReviewService;
import com.publishing.service.ReviewerService;
import com.publishing.service.ManuscriptService;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.geometry.Insets;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ReviewersController {

    @FXML private TableView<Reviewer> reviewersTable;
    @FXML private TableColumn<Reviewer, Long> idColumn;
    @FXML private TableColumn<Reviewer, String> fullNameColumn;
    @FXML private TableColumn<Reviewer, String> emailColumn;
    @FXML private TableColumn<Reviewer, String> expertiseColumn;
    @FXML private TableColumn<Reviewer, String> avgScoreColumn;
    @FXML private TextField searchField;
    @FXML private VBox detailsPane;

    private ReviewerService reviewerService;
    private ManuscriptService manuscriptService;
    private ReviewService reviewService;

    @FXML
    public void initialize() {
        MainApp app = MainApp.instance;
        if (app != null) {
            this.reviewerService = app.getReviewerService();
            this.manuscriptService = app.getManuscriptService();
            this.reviewService = app.getReviewService();
        }

        setupTableColumns();
        loadReviewers();
        reviewersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                showReviewerDetails(selected);
            }
        });
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(data -> new SimpleLongProperty(data.getValue().getReviewerId()).asObject());
        fullNameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getFirstName() + " " + data.getValue().getLastName()));
        emailColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        expertiseColumn.setCellValueFactory(data ->
                new SimpleStringProperty(String.join(", ", data.getValue().getExpertiseAreas())));
        avgScoreColumn.setCellValueFactory(data ->
                new SimpleStringProperty(String.format("%.1f", data.getValue().getAverageReviewScore())));
    }

    private void loadReviewers() {
        List<Reviewer> reviewers = reviewerService.findAll();
        reviewersTable.setItems(FXCollections.observableArrayList(reviewers));
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().trim();
        List<Reviewer> results = query.isEmpty()
                ? reviewerService.findAll()
                : reviewerService.search(query);
        reviewersTable.setItems(FXCollections.observableArrayList(results));
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadReviewers();
    }

    @FXML
    private void handleAddReviewer() {
        Dialog<Reviewer> dialog = new Dialog<>();
        dialog.setTitle("Добавить рецензента");
        dialog.setHeaderText("Заполните данные рецензента");

        ButtonType addBtn = new ButtonType("Добавить", ButtonBar.ButtonData.OTHER);
        ButtonType cancelBtn = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(addBtn, cancelBtn);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        TextField emailField = new TextField();
        TextField expertiseField = new TextField();
        TextField avgScoreField = new TextField();

        grid.add(new Label("Имя:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Фамилия:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Экспертиза (через запятую):"), 0, 3);
        grid.add(expertiseField, 1, 3);
        grid.add(new Label("Средний балл (0.0–5.0):"), 0, 4);
        grid.add(avgScoreField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Button addButton = (Button) dialog.getDialogPane().lookupButton(addBtn);
        addButton.setOnAction(event -> {
            try {
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String email = emailField.getText().trim();
                String expertise = expertiseField.getText().trim();
                String avgScoreStr = avgScoreField.getText().trim();

                if (firstName.isEmpty()) throw new IllegalArgumentException("Имя обязательно.");
                if (lastName.isEmpty()) throw new IllegalArgumentException("Фамилия обязательна.");
                if (email.isEmpty()) throw new IllegalArgumentException("Email обязателен.");
                if (!email.contains("@")) throw new IllegalArgumentException("Некорректный email.");
                if (avgScoreStr.isEmpty()) throw new IllegalArgumentException("Укажите средний балл.");

                double avgScore = Double.parseDouble(avgScoreStr);
                if (avgScore < 0 || avgScore > 5) throw new IllegalArgumentException("Балл должен быть от 0.0 до 5.0.");

                List<String> areas = expertise.isEmpty() ?
                        List.of() : List.of(expertise.split("\\s*,\\s*"));

                long maxId = reviewerService.findAll().stream()
                        .mapToLong(r -> r.getReviewerId() == null ? 0L : r.getReviewerId())
                        .max()
                        .orElse(0L);
                Reviewer reviewer = new Reviewer(maxId + 1, firstName, lastName, email, areas, avgScore);
                reviewerService.save(reviewer);
                loadReviewers();
                showInfo("Рецензент успешно добавлен!");
                dialog.close();
            } catch (Exception e) {
                String msg = e.getMessage();
                if (msg == null || msg.trim().isEmpty()) msg = "Ошибка при добавлении рецензента.";
                showWarning(msg);
            }
        });

        dialog.getDialogPane().setOnKeyReleased(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                addButton.fire();
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    @FXML
    private void handleEditReviewer() {
        Reviewer selected = reviewersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите рецензента для редактирования.");
            return;
        }

        Dialog<Reviewer> dialog = createReviewerDialog(selected);
        Optional<Reviewer> result = dialog.showAndWait();
        if (result.isPresent()) {
            loadReviewers();
            showInfo("Рецензент успешно обновлён!");
        }
    }

    private Dialog<Reviewer> createReviewerDialog(Reviewer existingReviewer) {
        Dialog<Reviewer> dialog = new Dialog<>();
        dialog.setTitle(existingReviewer == null ? "Добавить рецензента" : "Редактировать рецензента");
        dialog.setHeaderText(existingReviewer == null ? "Новый рецензент" : "Изменить данные рецензента");

        ButtonType saveButtonType = new ButtonType(existingReviewer == null ? "Добавить" : "Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("Имя");
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Фамилия");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField expertiseField = new TextField();
        expertiseField.setPromptText("Области экспертизы (через запятую)");
        TextField avgScoreField = new TextField();
        avgScoreField.setPromptText("Средний балл (0.0 - 5.0)");

        if (existingReviewer != null) {
            firstNameField.setText(existingReviewer.getFirstName());
            lastNameField.setText(existingReviewer.getLastName());
            emailField.setText(existingReviewer.getEmail());
            expertiseField.setText(String.join(", ", existingReviewer.getExpertiseAreas()));
            avgScoreField.setText(String.valueOf(existingReviewer.getAverageReviewScore()));
        }

        grid.add(new Label("Имя:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Фамилия:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Экспертиза:"), 0, 3);
        grid.add(expertiseField, 1, 3);
        grid.add(new Label("Средний балл:"), 0, 4);
        grid.add(avgScoreField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        BooleanBinding fieldsValid = Bindings.createBooleanBinding(() -> {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String avgScore = avgScoreField.getText().trim();
            return !firstName.isEmpty() && !lastName.isEmpty() && !email.isEmpty() && email.contains("@") &&
                    !avgScore.isEmpty();
        }, firstNameField.textProperty(), lastNameField.textProperty(), emailField.textProperty(), avgScoreField.textProperty());

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.disableProperty().bind(fieldsValid.not());

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String firstName = firstNameField.getText().trim();
                    String lastName = lastNameField.getText().trim();
                    String email = emailField.getText().trim();
                    List<String> expertise = expertiseField.getText().trim().isEmpty() ?
                            List.of() : List.of(expertiseField.getText().trim().split("\\s*,\\s*"));
                    double avgScore = Double.parseDouble(avgScoreField.getText().trim());

                    if (existingReviewer == null) {
                        Reviewer reviewer = new Reviewer(null, firstName, lastName, email, expertise, avgScore);
                        return reviewerService.save(reviewer);
                    } else {
                        existingReviewer.setFirstName(firstName);
                        existingReviewer.setLastName(lastName);
                        existingReviewer.setEmail(email);
                        existingReviewer.setExpertiseAreas(expertise);
                        existingReviewer.setAverageReviewScore(avgScore);
                        reviewerService.update(existingReviewer);
                        return existingReviewer;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showWarning("Ошибка при сохранении: " + e.getMessage());
                }
            }
            return null;
        });

        return dialog;
    }

    @FXML
    private void handleDeleteReviewer() {
        Reviewer selected = reviewersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите рецензента для удаления.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить рецензента '" + selected.getFirstName() + " " + selected.getLastName() + "'?");
        confirm.setHeaderText("Подтверждение удаления");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            reviewerService.delete(selected.getReviewerId());
            loadReviewers();
            detailsPane.getChildren().clear();
        }
    }

    @FXML
    private void handleAssignReview() {
        Reviewer selected = reviewersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите рецензента.");
            return;
        }

        // Только рукописи в статусе UNDER_REVIEW
        List<Manuscript> underReview = manuscriptService.findAll().stream()
                .filter(m -> "UNDER_REVIEW".equals(m.getStatus()))
                .collect(Collectors.toList());

        if (underReview.isEmpty()) {
            showInfo("Нет рукописей в статусе 'UNDER_REVIEW'.");
            return;
        }

        ChoiceDialog<Manuscript> dialog = new ChoiceDialog<>(underReview.get(0), underReview);
        dialog.setTitle("Назначить рецензию");
        dialog.setHeaderText("Выберите рукопись для рецензента: " + selected.getFirstName());
        dialog.setContentText("Рукопись:");

        dialog.showAndWait().ifPresent(manuscript -> {
            try {
                // Создаём новую рецензию
                Review review = new Review(
                        null, // ID
                        manuscript.getManuscriptId(),
                        selected.getReviewerId(),
                        null, // editorId — пока не используется
                        0, // score
                        "", // comments
                        "ASSIGNED", // recommendation
                        LocalDate.now() // reviewDate
                );
                reviewService.save(review);
                showInfo("Рецензия на '" + manuscript.getTitle() + "' назначена рецензенту '" +
                        selected.getFirstName() + " " + selected.getLastName() + "'.");
            } catch (Exception e) {
                e.printStackTrace();
                showWarning("Ошибка при назначении: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleWriteReview() {
        List<Review> allReviews = reviewService.findAll().stream()
                .filter(r -> "ASSIGNED".equals(r.getRecommendation()))
                .collect(Collectors.toList());

        if (allReviews.isEmpty()) {
            showInfo("Нет назначенных рецензий.");
            return;
        }

        ChoiceDialog<Review> dialog = new ChoiceDialog<>(allReviews.get(0), allReviews);
        dialog.setTitle("Написать рецензию");
        dialog.setHeaderText("Выберите рецензию для редактирования:");
        dialog.setContentText("Рецензия:");

        Optional<Review> result = dialog.showAndWait();
        result.ifPresent(review -> {
            try {
                Dialog<Review> editDialog = new Dialog<>();
                editDialog.setTitle("Редактировать рецензию");
                editDialog.setHeaderText("Рецензия на: " + manuscriptService.findById(review.getManuscriptId())
                        .map(Manuscript::getTitle)
                        .orElse("Неизвестная рукопись"));

                ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
                editDialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

                GridPane grid = new GridPane();
                grid.setHgap(10);
                grid.setVgap(10);
                grid.setPadding(new Insets(20));

                ComboBox<String> scoreBox = new ComboBox<>();
                scoreBox.getItems().addAll("1", "2", "3", "4", "5");
                scoreBox.setValue(String.valueOf(review.getScore()));

                ComboBox<String> recommendationBox = new ComboBox<>();
                recommendationBox.getItems().addAll("ACCEPT", "MINOR_REVISION", "MAJOR_REVISION", "REJECT");
                recommendationBox.setValue(review.getRecommendation());

                TextArea commentsField = new TextArea();
                commentsField.setText(review.getComments());
                commentsField.setPromptText("Комментарии");

                grid.add(new Label("Оценка:"), 0, 0);
                grid.add(scoreBox, 1, 0);
                grid.add(new Label("Рекомендация:"), 0, 1);
                grid.add(recommendationBox, 1, 1);
                grid.add(new Label("Комментарии:"), 0, 2);
                grid.add(commentsField, 1, 2);

                editDialog.getDialogPane().setContent(grid);

                editDialog.setResultConverter(button -> {
                    if (button == saveBtn) {
                        try {
                            int score = Integer.parseInt(scoreBox.getValue());
                            String recommendation = recommendationBox.getValue();
                            String comments = commentsField.getText().trim();

                            review.setScore(score);
                            review.setRecommendation(recommendation);
                            review.setComments(comments);
                            review.setReviewDate(LocalDate.now());

                            reviewService.update(review);
                            showInfo("Рецензия сохранена!");
                            return review;
                        } catch (Exception e) {
                            e.printStackTrace();
                            showWarning("Ошибка при сохранении: " + e.getMessage());
                        }
                    }
                    return null;
                });

                Optional<Review> editResult = editDialog.showAndWait();
                if (editResult.isPresent()) {
                    Manuscript manuscript = manuscriptService.findById(review.getManuscriptId()).orElse(null);
                    if (manuscript != null) {
                        manuscriptService.updateManuscriptStatusByReviews(manuscript.getManuscriptId(), reviewService);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                showWarning("Ошибка при загрузке рецензии: " + e.getMessage());
            }
        });
    }

    private void showReviewerDetails(Reviewer reviewer) {
        detailsPane.getChildren().clear();

        Label fullName = new Label("ФИО: " + reviewer.getFirstName() + " " + reviewer.getLastName());
        Label email = new Label("Email: " + reviewer.getEmail());
        Label expertise = new Label("Экспертиза: " + String.join(", ", reviewer.getExpertiseAreas()));
        Label avgScore = new Label("Средний балл: " + String.format("%.1f", reviewer.getAverageReviewScore()));

        for (Label l : List.of(fullName, email, expertise, avgScore)) {
            l.setFont(Font.font("System", 12));
            detailsPane.getChildren().add(l);
        }
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    @FXML
    private void goBack() {
        MainApp.instance.showDashboard();
    }
}