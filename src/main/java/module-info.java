module com.biblioteca {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.prefs;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    opens com.biblioteca to javafx.fxml;
    opens com.biblioteca.view to javafx.fxml;
    opens com.biblioteca.model to javafx.base, com.fasterxml.jackson.databind;

    exports com.biblioteca;
    exports com.biblioteca.model;
    exports com.biblioteca.view;
}