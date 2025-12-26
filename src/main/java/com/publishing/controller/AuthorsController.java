package com.publishing.controller;

import com.publishing.MainApp;
import com.publishing.model.Author;
import com.publishing.service.AuthorService;
import javafx.beans.property.SimpleIntegerProperty;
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

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AuthorsController {

    @FXML private TableView<Author> authorsTable;
    @FXML private TableColumn<Author, Long> idColumn;
    @FXML private TableColumn<Author, String> fullNameColumn;
    @FXML private TableColumn<Author, String> emailColumn;
    @FXML private TableColumn<Author, String> affiliationColumn;
    @FXML private TableColumn<Author, Integer> hIndexColumn;
    @FXML private TextField searchField;
    @FXML private VBox detailsPane;

    private AuthorService authorService;

    @FXML
    public void initialize() {
        MainApp app = MainApp.instance;
        if (app != null) {
            this.authorService = app.getAuthorService();
        }

        setupTableColumns();
        loadAuthors();
        authorsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                showAuthorDetails(selected);
            }
        });
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(data -> {
            Long id = data.getValue().getAuthorId();
            return new SimpleLongProperty(id == null ? 0L : id).asObject();
        });
        fullNameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getFirstName() + " " + data.getValue().getLastName()));
        emailColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        affiliationColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAffiliation()));
        hIndexColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getHIndex()).asObject());
    }

    private void loadAuthors() {
        List<Author> authors = authorService.findAll();
        authorsTable.setItems(FXCollections.observableArrayList(authors));
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().trim();
        List<Author> results = query.isEmpty()
                ? authorService.findAll()
                : authorService.search(query);
        authorsTable.setItems(FXCollections.observableArrayList(results));
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadAuthors();
    }

    @FXML
    private void handleAddAuthor() {
        Dialog<Author> dialog = createAuthorDialog(null);
        Optional<Author> result = dialog.showAndWait();
        if (result.isPresent()) {
            loadAuthors();
        }
    }

    @FXML
    private void handleEditAuthor() {
        Author selected = authorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите автора для редактирования.");
            return;
        }

        Dialog<Author> dialog = createAuthorDialog(selected);
        dialog.showAndWait();
        loadAuthors();
    }

    private Dialog<Author> createAuthorDialog(Author existingAuthor) {
        Dialog<Author> dialog = new Dialog<>();
        dialog.setTitle(existingAuthor == null ? "Добавить автора" : "Редактировать автора");
        dialog.setHeaderText(existingAuthor == null ? "Новый автор" : "Изменить данные автора");

        ButtonType saveBtn = new ButtonType(existingAuthor == null ? "Добавить" : "Сохранить", ButtonBar.ButtonData.OTHER);
        ButtonType cancelBtn = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(saveBtn, cancelBtn);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("Имя");
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Фамилия");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField affiliationField = new TextField();
        affiliationField.setPromptText("Учреждение");
        TextField hIndexField = new TextField();
        hIndexField.setPromptText("h-индекс");

        if (existingAuthor != null) {
            firstNameField.setText(existingAuthor.getFirstName());
            lastNameField.setText(existingAuthor.getLastName());
            emailField.setText(existingAuthor.getEmail());
            affiliationField.setText(existingAuthor.getAffiliation());
            hIndexField.setText(String.valueOf(existingAuthor.getHIndex()));
        }

        grid.add(new Label("Имя:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Фамилия:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Учреждение:"), 0, 3);
        grid.add(affiliationField, 1, 3);
        grid.add(new Label("h-индекс:"), 0, 4);
        grid.add(hIndexField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        // Обработка кнопки "Добавить/Сохранить"
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveBtn);
        saveButton.setOnAction(event -> {
            try {
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String email = emailField.getText().trim();
                String affiliation = affiliationField.getText().trim();
                String hIndexStr = hIndexField.getText().trim();

                if (firstName.isEmpty()) throw new IllegalArgumentException("Имя не может быть пустым.");
                if (lastName.isEmpty()) throw new IllegalArgumentException("Фамилия не может быть пустой.");
                if (email.isEmpty()) throw new IllegalArgumentException("Email обязателен.");
                if (!email.contains("@")) throw new IllegalArgumentException("Некорректный email.");
                if (affiliation.isEmpty()) throw new IllegalArgumentException("Учреждение обязательно.");
                if (hIndexStr.isEmpty()) throw new IllegalArgumentException("Укажите h-индекс.");

                int hIndex = Integer.parseInt(hIndexStr);
                if (hIndex < 0) throw new IllegalArgumentException("h-индекс не может быть отрицательным.");

                Author author;
                if (existingAuthor == null) {
                    // Генерация ID
                    long maxId = authorService.findAll().stream()
                            .mapToLong(a -> a.getAuthorId() == null ? 0L : a.getAuthorId())
                            .max()
                            .orElse(0L);
                    author = new Author(maxId + 1, firstName, lastName, email, affiliation, hIndex);
                    authorService.save(author);
                } else {
                    existingAuthor.setFirstName(firstName);
                    existingAuthor.setLastName(lastName);
                    existingAuthor.setEmail(email);
                    existingAuthor.setAffiliation(affiliation);
                    existingAuthor.setHIndex(hIndex);
                    authorService.update(existingAuthor);
                    author = existingAuthor;
                }

                loadAuthors();
                showInfo(existingAuthor == null ? "Автор успешно добавлен!" : "Автор успешно обновлён!");
                dialog.close();

            } catch (Exception e) {
                String msg = e.getMessage();
                if (msg == null || msg.trim().isEmpty()) {
                    msg = "Произошла ошибка при сохранении автора.";
                }
                showWarning(msg);
            }
        });

        // Поддержка Enter
        dialog.getDialogPane().setOnKeyReleased(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                saveButton.fire();
                event.consume();
            }
        });

        return dialog;
    }

    @FXML
    private void handleDeleteAuthor() {
        Author selected = authorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите автора для удаления.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить автора '" + selected.getFirstName() + " " + selected.getLastName() + "'?");
        confirm.setHeaderText("Подтверждение удаления");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            authorService.delete(selected.getAuthorId());
            loadAuthors();
            detailsPane.getChildren().clear();
        }
    }

    private void showAuthorDetails(Author author) {
        detailsPane.getChildren().clear();

        Label fullName = new Label("ФИО: " + author.getFirstName() + " " + author.getLastName());
        Label email = new Label("Email: " + author.getEmail());
        Label affiliation = new Label("Учреждение: " + author.getAffiliation());
        Label hIndex = new Label("h-индекс: " + author.getHIndex());

        for (Label l : List.of(fullName, email, affiliation, hIndex)) {
            l.setFont(Font.font("System", 12));
            detailsPane.getChildren().add(l);
        }
    }

    private void showWarning(String message) {
        DialogHelper.showWarning(message);
    }

    private void showInfo(String message) {
        DialogHelper.showInfo(message);
    }

    @FXML
    private void goBack() {
        MainApp.instance.showDashboard();
    }
}