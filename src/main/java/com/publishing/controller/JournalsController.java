package com.publishing.controller;

import com.publishing.MainApp;
import com.publishing.model.Journal;
import com.publishing.model.Manuscript;
import com.publishing.model.Publication;
import com.publishing.model.Issue;
import com.publishing.service.*;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class JournalsController {

    @FXML private TableView<Journal> journalsTable;
    @FXML private TableColumn<Journal, Long> idColumn;
    @FXML private TableColumn<Journal, String> nameColumn;
    @FXML private TableColumn<Journal, String> impactColumn;
    @FXML private TableColumn<Journal, String> frequencyColumn;

    private JournalService journalService;
    private ManuscriptService manuscriptService;
    private IssueService issueService;
    private PublicationService publicationService;

    @FXML
    public void initialize() {
        MainApp app = MainApp.instance;
        if (app != null) {
            this.journalService = app.getJournalService();
            this.manuscriptService = app.getManuscriptService();
            this.issueService = app.getIssueService();
            this.publicationService = app.getPublicationService();
        }

        setupTableColumns();
        loadJournals();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(data -> new SimpleLongProperty(data.getValue().getJournalId()).asObject());
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        impactColumn.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getImpactFactor())));
        frequencyColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getPublicationFrequency()));
    }

    private void loadJournals() {
        List<Journal> journals = journalService.findAll();
        journalsTable.setItems(FXCollections.observableArrayList(journals));
    }

    @FXML
    private void handleAddJournal() {
        Dialog<Journal> dialog = new Dialog<>();
        dialog.setTitle("Добавить журнал");
        dialog.setHeaderText("Заполните данные журнала");

        ButtonType addBtn = new ButtonType("Добавить", ButtonBar.ButtonData.OTHER);
        ButtonType cancelBtn = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(addBtn, cancelBtn);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField impactField = new TextField();
        ComboBox<String> freqBox = new ComboBox<>();
        freqBox.getItems().addAll("MONTHLY", "QUARTERLY", "BIANNUAL");

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Импакт-фактор:"), 0, 1);
        grid.add(impactField, 1, 1);
        grid.add(new Label("Периодичность:"), 0, 2);
        grid.add(freqBox, 1, 2);

        dialog.getDialogPane().setContent(grid);

        Button addButton = (Button) dialog.getDialogPane().lookupButton(addBtn);
        addButton.setOnAction(event -> {
            try {
                String name = nameField.getText().trim();
                String impactStr = impactField.getText().trim();
                String freq = freqBox.getValue();

                if (name.isEmpty()) throw new IllegalArgumentException("Название обязательно.");
                if (impactStr.isEmpty()) throw new IllegalArgumentException("Укажите импакт-фактор.");
                if (freq == null) throw new IllegalArgumentException("Выберите периодичность.");

                double impact = Double.parseDouble(impactStr);
                if (impact < 0) throw new IllegalArgumentException("Импакт-фактор не может быть отрицательным.");

                long maxId = journalService.findAll().stream()
                        .mapToLong(j -> j.getJournalId() == null ? 0L : j.getJournalId())
                        .max()
                        .orElse(0L);
                Journal journal = new Journal(maxId + 1, name, impact, freq);
                journalService.save(journal);
                loadJournals();
                showInfo("Журнал успешно добавлен!");
                dialog.close();
            } catch (Exception e) {
                String msg = e.getMessage();
                if (msg == null || msg.trim().isEmpty()) msg = "Ошибка при добавлении журнала.";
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
    private void handleEditJournal() {
        Journal selected = journalsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите журнал.");
            return;
        }
        Dialog<Journal> dialog = createJournalDialog(selected);
        Optional<Journal> result = dialog.showAndWait();
        if (result.isPresent()) {
            loadJournals();
            showInfo("Журнал обновлён!");
        }
    }

    @FXML
    private void handleDeleteJournal() {
        Journal selected = journalsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите журнал.");
            return;
        }
        if (confirm("Удалить журнал '" + selected.getName() + "'?")) {
            journalService.delete(selected.getJournalId());
            loadJournals();
            showInfo("Журнал удален успешно!");
        }
    }

    @FXML
    private void handleCreateIssue() {
        Journal selected = journalsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите журнал.");
            return;
        }

        List<Manuscript> accepted = manuscriptService.findAll().stream()
                .filter(m -> "ACCEPTED".equals(m.getStatus()))
                .collect(Collectors.toList());

        if (accepted.isEmpty()) {
            showInfo("Нет рукописей со статусом 'ACCEPTED'.");
            return;
        }

        Dialog<Issue> dialog = new Dialog<>();
        dialog.setTitle("Создать выпуск");
        dialog.setHeaderText("Журнал: " + selected.getName());

        ButtonType createBtn = new ButtonType("Создать", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField volumeField = new TextField();
        volumeField.setPromptText("Том (например, 15)");
        TextField numberField = new TextField();
        numberField.setPromptText("Номер (например, 4)");
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now());

        ListView<Manuscript> manuscriptsList = new ListView<>();
        manuscriptsList.setItems(FXCollections.observableArrayList(accepted));
        manuscriptsList.setPrefHeight(150);
        manuscriptsList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        grid.add(new Label("Том:"), 0, 0);
        grid.add(volumeField, 1, 0);
        grid.add(new Label("Номер:"), 0, 1);
        grid.add(numberField, 1, 1);
        grid.add(new Label("Дата выпуска:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("Выберите рукописи:"), 0, 3);
        grid.add(manuscriptsList, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button == createBtn) {
                try {
                    int volume = Integer.parseInt(volumeField.getText().trim());
                    int number = Integer.parseInt(numberField.getText().trim());
                    LocalDate date = datePicker.getValue();

                    List<Manuscript> selectedManuscripts = manuscriptsList.getSelectionModel().getSelectedItems();
                    if (selectedManuscripts.isEmpty()) {
                        showWarning("Выберите хотя бы одну рукопись.");
                        return null;
                    }

                    Issue issue = new Issue(
                            null,
                            selected.getJournalId(),
                            volume,
                            number,
                            date,
                            selectedManuscripts.stream().map(Manuscript::getManuscriptId).collect(Collectors.toList())
                    );
                    issue = issueService.save(issue);

                    for (Manuscript m : selectedManuscripts) {
                        int pageCount = (int) Math.ceil(m.getWordCount() / 250.0);
                        double feePaid = pageCount * 10.0;

                        Publication pub = new Publication(
                                null,
                                m.getManuscriptId(),
                                issue.getIssueId(),
                                selected.getJournalId(),
                                date,
                                pageCount,
                                feePaid
                        );
                        publicationService.save(pub);

                        m.setStatus("PUBLISHED");
                        manuscriptService.update(m);
                    }

                    showInfo("Выпуск создан!\nОпубликовано " + selectedManuscripts.size() + " рукописей.");
                    return issue;
                } catch (Exception e) {
                    e.printStackTrace();
                    showWarning("Ошибка: " + e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private Dialog<Journal> createJournalDialog(Journal journal) {
        Dialog<Journal> dialog = new Dialog<>();
        dialog.setTitle(journal == null ? "Новый журнал" : "Редактировать журнал");
        dialog.setHeaderText(null);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        nameField.setPromptText("Название журнала");
        TextField impactField = new TextField();
        impactField.setPromptText("Импакт-фактор (например, 2.8)");
        ComboBox<String> freqBox = new ComboBox<>();
        freqBox.getItems().addAll("MONTHLY", "QUARTERLY", "BIANNUAL");
        freqBox.setPromptText("Периодичность");

        if (journal != null) {
            nameField.setText(journal.getName());
            impactField.setText(String.valueOf(journal.getImpactFactor()));
            freqBox.setValue(journal.getPublicationFrequency());
        }

        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Импакт-фактор:"), 0, 1);
        grid.add(impactField, 1, 1);
        grid.add(new Label("Периодичность:"), 0, 2);
        grid.add(freqBox, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                try {
                    String name = nameField.getText().trim();
                    double impact = Double.parseDouble(impactField.getText().trim());
                    String freq = freqBox.getValue();

                    if (name.isEmpty() || freq == null) {
                        showWarning("Заполните все поля.");
                        return null;
                    }

                    if (journal == null) {
                        return journalService.save(new Journal(null, name, impact, freq));
                    } else {
                        journal.setName(name);
                        journal.setImpactFactor(impact);
                        journal.setPublicationFrequency(freq);
                        journalService.update(journal);
                        return journal;
                    }
                } catch (Exception e) {
                    showWarning("Ошибка: " + e.getMessage());
                }
            }
            return null;
        });

        return dialog;
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    @FXML
    private void goBack() {
        MainApp.instance.showDashboard();
    }
}