package com.publishing.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.Dialog;

public class DialogHelper {

    public static void showError(String message) {
        if (message == null || message.trim().isEmpty()) {
            message = "Произошла неизвестная ошибка.";
        }
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    public static void showWarning(String message) {
        if (message == null || message.trim().isEmpty()) {
            message = "Проверьте введённые данные.";
        }
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    public static void showInfo(String message) {
        if (message == null || message.trim().isEmpty()) {
            message = "Операция выполнена успешно.";
        }
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    // Запрещает закрытие диалога при ошибке
    public static void preventDialogClose(Dialog<?> dialog) {
        // Ничего не делаем — закрытие управляется вручную
    }
}