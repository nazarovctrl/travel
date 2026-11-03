module com.example.travelproject {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;
    requires java.sql;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires com.fasterxml.jackson.annotation;
    requires java.desktop;
    requires kernel;
    requires layout;
    requires org.apache.poi.poi;

    opens com.example.travelproject.core to com.fasterxml.jackson.databind;

    opens com.example.travelproject to javafx.fxml;
    exports com.example.travelproject;
    exports com.example.travelproject.core;
}