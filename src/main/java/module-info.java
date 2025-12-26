module publishing.system {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    opens com.publishing to javafx.fxml;
    opens com.publishing.controller to javafx.fxml;
    opens com.publishing.model to com.fasterxml.jackson.databind;

    exports com.publishing;
    exports com.publishing.controller;
    exports com.publishing.model;
}