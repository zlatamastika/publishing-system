package com.publishing.controller;

import com.publishing.MainApp;
import com.publishing.model.Author;
import com.publishing.model.Editor;
import com.publishing.model.Manuscript;
import com.publishing.model.Reviewer;
import com.publishing.service.AuthorService;
import com.publishing.service.EditorService;
import com.publishing.service.ManuscriptService;
import com.publishing.service.ReviewerService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.geometry.Insets;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ManuscriptsController {

    @FXML private TableView<Manuscript> manuscriptsTable;
    @FXML private TableColumn<Manuscript, Long> idCol;
    @FXML private TableColumn<Manuscript, String> titleCol;
    @FXML private TableColumn<Manuscript, String> statusCol;
    @FXML private TableColumn<Manuscript, String> authorCol;
    @FXML private TableColumn<Manuscript, Integer> wordsCol;
    @FXML private TableColumn<Manuscript, LocalDate> dateCol;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private VBox detailsPane;

    private ManuscriptService manuscriptService;
    private AuthorService authorService;
    private EditorService editorService;
    private ReviewerService reviewerService;

    @FXML
    public void initialize() {
        MainApp app = MainApp.instance;
        if (app != null) {
            this.manuscriptService = app.getManuscriptService();
            this.authorService = app.getAuthorService();
            this.editorService = app.getEditorService();
            this.reviewerService = app.getReviewerService();
        }

        setupTableColumns();
        loadManuscripts();
        manuscriptsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                showManuscriptDetails(selected);
            }
        });

        statusFilter.getItems().addAll(
                "Все",
                "SUBMITTED",
                "UNDER_REVIEW",
                "REVISION_REQUESTED",
                "ACCEPTED",
                "REJECTED",
                "PUBLISHED"
        );
        statusFilter.setValue("Все");
    }

    private void setupTableColumns() {
        idCol.setCellValueFactory(data ->
                new SimpleLongProperty(data.getValue().getManuscriptId() == null ? 0L : data.getValue().getManuscriptId()).asObject());
        titleCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getTitle()));
        statusCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStatus()));
        authorCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        authorService.findById(data.getValue().getAuthorId())
                                .map(a -> a.getFirstName() + " " + a.getLastName())
                                .orElse("Неизвестен")
                ));
        wordsCol.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getWordCount()).asObject());
        dateCol.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getSubmissionDate()));
    }

    private void loadManuscripts() {
        List<Manuscript> manuscripts = manuscriptService.findAll();
        manuscriptsTable.setItems(FXCollections.observableArrayList(manuscripts));
    }

    @FXML
    private void handleFilter() {
        String query = searchField.getText().trim();
        String status = statusFilter.getValue() == null ? "Все" : statusFilter.getValue();
        List<Manuscript> filtered = manuscriptService.findAll();

        if (!query.isEmpty()) {
            filtered = filtered.stream()
                    .filter(m -> m.getTitle().toLowerCase().contains(query.toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (!"Все".equals(status)) {
            filtered = filtered.stream()
                    .filter(m -> m.getStatus().equals(status))
                    .collect(Collectors.toList());
        }

        manuscriptsTable.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    private void handleClearFilter() {
        searchField.clear();
        statusFilter.setValue("Все");
        loadManuscripts();
    }

    @FXML
    private void handleChangeStatus() {
        Manuscript selected = manuscriptsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Выберите рукопись.");
            return;
        }

        List<String> statuses = Arrays.asList(
                "SUBMITTED",
                "UNDER_REVIEW",
                "REVISION_REQUESTED",
                "ACCEPTED",
                "REJECTED",
                "PUBLISHED"
        );
        ChoiceDialog<String> dialog = new ChoiceDialog<>(selected.getStatus(), statuses);
        dialog.setTitle("Изменить статус");
        dialog.setHeaderText("Текущий статус: " + selected.getStatus());
        dialog.setContentText("Новый статус:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newStatus -> {
            selected.setStatus(newStatus);
            manuscriptService.update(selected);
            loadManuscripts();
        });
    }

    @FXML
    private void handleDeleteManuscript() {
        Manuscript selected = manuscriptsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Выберите рукопись для удаления.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить рукопись \"" + selected.getTitle() + "\"?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            manuscriptService.delete(selected.getManuscriptId());
            loadManuscripts();
            detailsPane.getChildren().clear();
        }
    }

    @FXML
    private void handleAddManuscript() {
        Dialog<Manuscript> dialog = new Dialog<>();
        dialog.setTitle("Добавить новую рукопись");
        dialog.setHeaderText("Заполните данные рукописи");

        ButtonType addBtn = new ButtonType("Добавить", ButtonBar.ButtonData.OTHER);
        ButtonType cancelBtn = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(addBtn, cancelBtn);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        titleField.setPromptText("Название");
        TextField subjectAreaField = new TextField();
        subjectAreaField.setPromptText("Тематическая область");

        ComboBox<Author> authorCombo = new ComboBox<>();
        authorCombo.setPromptText("Выберите автора");
        authorCombo.setItems(FXCollections.observableArrayList(authorService.findAll()));
        authorCombo.setCellFactory(lv -> new ListCell<Author>() {
            @Override
            protected void updateItem(Author item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null ? "" : item.getFirstName() + " " + item.getLastName());
            }
        });

        TextField wordCountField = new TextField();
        wordCountField.setPromptText("Количество слов");

        grid.add(new Label("Название:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Тема:"), 0, 1);
        grid.add(subjectAreaField, 1, 1);
        grid.add(new Label("Автор:"), 0, 2);
        grid.add(authorCombo, 1, 2);
        grid.add(new Label("Слова:"), 0, 3);
        grid.add(wordCountField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Button addButton = (Button) dialog.getDialogPane().lookupButton(addBtn);
        addButton.setOnAction(event -> {
            try {
                String title = titleField.getText().trim();
                String subjectArea = subjectAreaField.getText().trim();
                Author author = authorCombo.getValue();
                String wordCountStr = wordCountField.getText().trim();

                if (title.isEmpty()) throw new IllegalArgumentException("Укажите название рукописи.");
                if (subjectArea.isEmpty()) throw new IllegalArgumentException("Укажите тематическую область.");
                if (author == null) throw new IllegalArgumentException("Выберите автора.");
                if (wordCountStr.isEmpty()) throw new IllegalArgumentException("Укажите количество слов.");

                int wordCount = Integer.parseInt(wordCountStr);
                if (wordCount <= 0) throw new IllegalArgumentException("Количество слов должно быть положительным.");

                long maxId = manuscriptService.findAll().stream()
                        .mapToLong(m -> m.getManuscriptId() == null ? 0L : m.getManuscriptId())
                        .max()
                        .orElse(0L);
                Manuscript manuscript = new Manuscript(
                        maxId + 1,
                        title,
                        author.getAuthorId(),
                        LocalDate.now(),
                        wordCount,
                        "SUBMITTED",
                        subjectArea
                );
                manuscriptService.save(manuscript);
                loadManuscripts();
                showInfo("Рукопись успешно добавлена!");
                dialog.close();
            } catch (Exception e) {
                String msg = e.getMessage();
                if (msg == null || msg.trim().isEmpty()) {
                    msg = "Ошибка при добавлении рукописи.";
                }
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
    private void handleAssignEditor() {
        Manuscript selected = manuscriptsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите рукопись.");
            return;
        }

        if (!"SUBMITTED".equals(selected.getStatus())) {
            showWarning("Редактора можно назначить только на рукопись в статусе 'SUBMITTED'.");
            return;
        }

        List<Editor> allEditors = editorService.findAll().stream()
                .filter(Editor::isActive)
                .collect(Collectors.toList());

        if (allEditors.isEmpty()) {
            showInfo("Нет активных редакторов.");
            return;
        }

        ChoiceDialog<Editor> dialog = new ChoiceDialog<>(allEditors.get(0), allEditors);
        dialog.setTitle("Назначить редактора");
        dialog.setHeaderText("Выберите редактора для рукописи:\n" + selected.getTitle());
        dialog.setContentText("Редактор:");

        Optional<Editor> result = dialog.showAndWait();
        result.ifPresent(editor -> {
            try {
                selected.setEditorId(editor.getEditorId());
                selected.setStatus("UNDER_REVIEW");
                manuscriptService.update(selected);
                loadManuscripts();
                showInfo("Рукопись '" + selected.getTitle() + "' назначена редактору '" +
                        editor.getFirstName() + " " + editor.getLastName() + "'.\n" +
                        "Статус изменён на 'UNDER_REVIEW'.");
            } catch (Exception e) {
                e.printStackTrace();
                showWarning("Ошибка при назначении: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleAssignReviewer() {
        Manuscript selected = manuscriptsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите рукопись.");
            return;
        }

        if (!"UNDER_REVIEW".equals(selected.getStatus())) {
            showWarning("Рецензента можно назначить только на рукопись в статусе 'UNDER_REVIEW'.");
            return;
        }

        List<Reviewer> allReviewers = reviewerService.findAll();
        if (allReviewers.isEmpty()) {
            showInfo("Нет доступных рецензентов.");
            return;
        }

        ChoiceDialog<Reviewer> dialog = new ChoiceDialog<>(allReviewers.get(0), allReviewers);
        dialog.setTitle("Назначить рецензента");
        dialog.setHeaderText("Выберите рецензента для рукописи:\n" + selected.getTitle());
        dialog.setContentText("Рецензент:");

        Optional<Reviewer> result = dialog.showAndWait();
        result.ifPresent(reviewer -> {
            try {
                com.publishing.model.Review review = new com.publishing.model.Review(
                        null,
                        selected.getManuscriptId(),
                        reviewer.getReviewerId(),
                        null,
                        0,
                        "",
                        "ASSIGNED",
                        LocalDate.now()
                );
                com.publishing.service.ReviewService reviewService = MainApp.instance.getReviewService();
                reviewService.save(review);
                loadManuscripts();
                showInfo("Рецензент '" + reviewer.getFirstName() + " " + reviewer.getLastName() +
                        "' назначен на рукопись '" + selected.getTitle() + "'.");
            } catch (Exception e) {
                e.printStackTrace();
                showWarning("Ошибка при назначении: " + e.getMessage());
            }
        });
    }

    private void showManuscriptDetails(Manuscript manuscript) {
        detailsPane.getChildren().clear();

        String authorName = authorService.findById(manuscript.getAuthorId())
                .map(a -> a.getFirstName() + " " + a.getLastName())
                .orElse("Неизвестен");

        Label title = new Label("Название: " + manuscript.getTitle());
        Label author = new Label("Автор: " + authorName);
        Label status = new Label("Статус: " + manuscript.getStatus());
        Label subject = new Label("Тема: " + manuscript.getSubjectArea());
        Label words = new Label("Слов: " + manuscript.getWordCount());
        Label submission = new Label("Дата подачи: " + manuscript.getSubmissionDate());
        Label processing = new Label("В обработке: " + manuscript.getProcessingDays() + " дней");

        for (Label l : List.of(title, author, status, subject, words, submission, processing)) {
            l.setFont(Font.font("System", 12));
            detailsPane.getChildren().add(l);
        }
    }

    private void showAlert(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    private void showInfo(String message) {
        if (message == null || message.trim().isEmpty()) {
            System.out.println("WARNING: showInfo called with empty message");
            return;
        }
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    private void showWarning(String message) {
        DialogHelper.showWarning(message);
    }

    @FXML
    private void goBack() {
        MainApp.instance.showDashboard();
    }
}