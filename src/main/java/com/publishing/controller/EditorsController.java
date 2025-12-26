package com.publishing.controller;

import com.publishing.MainApp;
import com.publishing.model.Editor;
import com.publishing.model.Manuscript;
import com.publishing.service.EditorService;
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

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EditorsController {

    @FXML private TableView<Editor> editorsTable;
    @FXML private TableColumn<Editor, Long> idColumn;
    @FXML private TableColumn<Editor, String> fullNameColumn;
    @FXML private TableColumn<Editor, String> emailColumn;
    @FXML private TableColumn<Editor, String> subjectAreasColumn;
    @FXML private TableColumn<Editor, String> activeColumn;
    @FXML private TextField searchField;
    @FXML private VBox detailsPane;

    private EditorService editorService;
    private ManuscriptService manuscriptService;

    @FXML
    public void initialize() {
        MainApp app = MainApp.instance;
        if (app != null) {
            this.editorService = app.getEditorService();
            this.manuscriptService = app.getManuscriptService();
        }

        setupTableColumns();
        loadEditors();
        editorsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                showEditorDetails(selected);
            }
        });
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(data -> new SimpleLongProperty(data.getValue().getEditorId()).asObject());
        fullNameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getFirstName() + " " + data.getValue().getLastName()));
        emailColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        subjectAreasColumn.setCellValueFactory(data ->
                new SimpleStringProperty(String.join(", ", data.getValue().getAssignedSubjectAreas())));
        activeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().isActive() ? "Да" : "Нет"));
    }

    private void loadEditors() {
        List<Editor> editors = editorService.findAll();
        editorsTable.setItems(FXCollections.observableArrayList(editors));
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().trim();
        List<Editor> results = query.isEmpty()
                ? editorService.findAll()
                : editorService.search(query);
        editorsTable.setItems(FXCollections.observableArrayList(results));
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        loadEditors();
    }

    @FXML
    private void handleAddEditor() {
        Dialog<Editor> dialog = new Dialog<>();
        dialog.setTitle("Добавить редактора");
        dialog.setHeaderText("Заполните данные редактора");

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
        TextField subjectAreasField = new TextField();
        CheckBox activeCheckBox = new CheckBox("Активен");

        grid.add(new Label("Имя:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Фамилия:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Тематики (через запятую):"), 0, 3);
        grid.add(subjectAreasField, 1, 3);
        grid.add(new Label("Статус:"), 0, 4);
        grid.add(activeCheckBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Button addButton = (Button) dialog.getDialogPane().lookupButton(addBtn);
        addButton.setOnAction(event -> {
            try {
                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();
                String email = emailField.getText().trim();
                String subjectAreas = subjectAreasField.getText().trim();
                boolean active = activeCheckBox.isSelected();

                if (firstName.isEmpty()) throw new IllegalArgumentException("Имя обязательно.");
                if (lastName.isEmpty()) throw new IllegalArgumentException("Фамилия обязательна.");
                if (email.isEmpty()) throw new IllegalArgumentException("Email обязателен.");
                if (!email.contains("@")) throw new IllegalArgumentException("Некорректный email.");

                List<String> areas = subjectAreas.isEmpty() ?
                        List.of() : List.of(subjectAreas.split("\\s*,\\s*"));

                long maxId = editorService.findAll().stream()
                        .mapToLong(e -> e.getEditorId() == null ? 0L : e.getEditorId())
                        .max()
                        .orElse(0L);
                Editor editor = new Editor(maxId + 1, firstName, lastName, email, areas, active);
                editorService.save(editor);
                loadEditors();
                showInfo("Редактор успешно добавлен!");
                dialog.close();
            } catch (Exception e) {
                String msg = e.getMessage();
                if (msg == null || msg.trim().isEmpty()) {
                    msg = "Ошибка при добавлении редактора.";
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
    private void handleEditEditor() {
        Editor selected = editorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите редактора для редактирования.");
            return;
        }

        Dialog<Editor> dialog = createEditorDialog(selected);
        Optional<Editor> result = dialog.showAndWait();
        if (result.isPresent()) {
            loadEditors();
            showInfo("Редактор успешно обновлён!");
        }
    }



    private Dialog<Editor> createEditorDialog(Editor existingEditor) {
        Dialog<Editor> dialog = new Dialog<>();
        dialog.setTitle(existingEditor == null ? "Добавить редактора" : "Редактировать редактора");
        dialog.setHeaderText(existingEditor == null ? "Новый редактор" : "Изменить данные редактора");

        ButtonType saveButtonType = new ButtonType(existingEditor == null ? "Добавить" : "Сохранить", ButtonBar.ButtonData.OK_DONE);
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
        TextField subjectAreasField = new TextField();
        subjectAreasField.setPromptText("Тематики (через запятую)");
        CheckBox activeCheckBox = new CheckBox("Активен");

        if (existingEditor != null) {
            firstNameField.setText(existingEditor.getFirstName());
            lastNameField.setText(existingEditor.getLastName());
            emailField.setText(existingEditor.getEmail());
            subjectAreasField.setText(String.join(", ", existingEditor.getAssignedSubjectAreas()));
            activeCheckBox.setSelected(existingEditor.isActive());
        }

        grid.add(new Label("Имя:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Фамилия:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Тематики:"), 0, 3);
        grid.add(subjectAreasField, 1, 3);
        grid.add(new Label("Статус:"), 0, 4);
        grid.add(activeCheckBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        BooleanBinding fieldsValid = Bindings.createBooleanBinding(() ->
                        !firstNameField.getText().trim().isEmpty() &&
                                !lastNameField.getText().trim().isEmpty() &&
                                !emailField.getText().trim().isEmpty() &&
                                emailField.getText().trim().contains("@"),
                firstNameField.textProperty(), lastNameField.textProperty(), emailField.textProperty());

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.disableProperty().bind(fieldsValid.not());

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String firstName = firstNameField.getText().trim();
                    String lastName = lastNameField.getText().trim();
                    String email = emailField.getText().trim();
                    List<String> subjectAreas = subjectAreasField.getText().trim().isEmpty() ?
                            List.of() : List.of(subjectAreasField.getText().trim().split("\\s*,\\s*"));
                    boolean active = activeCheckBox.isSelected();

                    if (existingEditor == null) {
                        Editor editor = new Editor(null, firstName, lastName, email, subjectAreas, active);
                        return editorService.save(editor);
                    } else {
                        existingEditor.setFirstName(firstName);
                        existingEditor.setLastName(lastName);
                        existingEditor.setEmail(email);
                        existingEditor.setAssignedSubjectAreas(subjectAreas);
                        existingEditor.setActive(active);
                        editorService.update(existingEditor);
                        return existingEditor;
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
    private void handleDeleteEditor() {
        Editor selected = editorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите редактора для удаления.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить редактора '" + selected.getFirstName() + " " + selected.getLastName() + "'?");
        confirm.setHeaderText("Подтверждение удаления");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            editorService.delete(selected.getEditorId());
            loadEditors();
            detailsPane.getChildren().clear();
        }
    }

    @FXML
    private void handleAssignManuscript() {
        Editor selected = editorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите редактора.");
            return;
        }

        // Показываем только рукописи со статусом SUBMITTED
        List<Manuscript> submittable = manuscriptService.findAll().stream()
                .filter(m -> "SUBMITTED".equals(m.getStatus()))
                .collect(Collectors.toList());

        if (submittable.isEmpty()) {
            showInfo("Нет рукописей в статусе 'SUBMITTED'.");
            return;
        }

        ChoiceDialog<Manuscript> dialog = new ChoiceDialog<>(submittable.get(0), submittable);
        dialog.setTitle("Назначить рукопись");
        dialog.setHeaderText("Выберите рукопись для редактора: " + selected.getFirstName());
        dialog.setContentText("Рукопись:");

        dialog.showAndWait().ifPresent(manuscript -> {
            try {
                // Назначаем редактора
                manuscript.setEditorId(selected.getEditorId());
                // Меняем статус
                manuscript.setStatus("UNDER_REVIEW");
                manuscriptService.update(manuscript);
                showInfo("Рукопись '" + manuscript.getTitle() + "' назначена редактору '" +
                        selected.getFirstName() + " " + selected.getLastName() + "'.\n" +
                        "Статус изменён на 'UNDER_REVIEW'.");
            } catch (Exception e) {
                e.printStackTrace();
                showWarning("Ошибка при назначении: " + e.getMessage());
            }
        });
    }

    private void showEditorDetails(Editor editor) {
        detailsPane.getChildren().clear();

        Label fullName = new Label("ФИО: " + editor.getFirstName() + " " + editor.getLastName());
        Label email = new Label("Email: " + editor.getEmail());
        Label subjectAreas = new Label("Тематики: " + String.join(", ", editor.getAssignedSubjectAreas()));
        Label active = new Label("Статус: " + (editor.isActive() ? "Активен" : "Неактивен"));

        for (Label l : List.of(fullName, email, subjectAreas, active)) {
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