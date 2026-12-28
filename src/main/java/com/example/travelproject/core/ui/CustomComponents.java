package com.example.travelproject.core.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CustomComponents {
    public static Label fieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #374151;");
        VBox.setMargin(lbl, new Insets(8, 0, 2, 0));
        return lbl;
    }

    /** Bold divider label used to separate universal fields from type-specific ones. */
    public static Label sectionDivider(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1D4ED8;");
        lbl.setMaxWidth(Double.MAX_VALUE);
        lbl.setPadding(new Insets(16, 0, 4, 0));
        return lbl;
    }

    public static TextField createTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(inputStyle());
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    public static TextArea createTextArea(String prompt) {
        TextArea ta = new TextArea();
        ta.setPromptText(prompt);
        ta.setPrefRowCount(3);
        ta.setWrapText(true);
        ta.setStyle(inputStyle() + " -fx-pref-row-count: 3;");
        ta.setMaxWidth(Double.MAX_VALUE);
        return ta;
    }

    public static ComboBox<String> createComboBox(String... options) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll(options);
        cb.setPromptText("Select…");
        cb.setStyle(comboStyle());
        cb.setMaxWidth(Double.MAX_VALUE);
        return cb;
    }

    // calendar picker that shows and reads dates as dd/MM/yyyy.
    // days outside [min, max] are greyed out, null means no limit
    public static DatePicker createDatePicker(String prompt, LocalDate min, LocalDate max) {
        DatePicker dp = new DatePicker();
        dp.setPromptText(prompt);
        dp.setEditable(false);
        dp.setStyle(comboStyle());
        dp.setMaxWidth(Double.MAX_VALUE);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        dp.setConverter(new StringConverter<LocalDate>() {
            public String toString(LocalDate date) {
                return date == null ? "" : fmt.format(date);
            }

            public LocalDate fromString(String text) {
                return (text == null || text.isBlank()) ? null : LocalDate.parse(text, fmt);
            }
        });
        limitDates(dp, min, max);
        return dp;
    }

    public static void limitDates(DatePicker dp, LocalDate min, LocalDate max) {
        dp.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                boolean tooEarly = min != null && date.isBefore(min);
                boolean tooLate = max != null && date.isAfter(max);
                setDisable(empty || tooEarly || tooLate);
            }
        });
    }

    /** Inline row: label on the left, SwitchButton on the right */
    public static HBox toggleRow(String labelText, SwitchButton sw) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #374151;");
        HBox row = new HBox(15, lbl, sw);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(row, new Insets(12, 0, 4, 0));
        return row;
    }

    public static String inputStyle() {
        return "-fx-background-color: #F3F4F6; -fx-background-radius: 10; " +
                "-fx-border-color: transparent; -fx-font-size: 14px; -fx-padding: 10 14;";
    }

    public static String comboStyle() {
        return "-fx-background-color: #F3F4F6; -fx-background-radius: 10; " +
                "-fx-border-color: transparent; -fx-font-size: 14px;";
    }

    // ── Validation helpers ────────────────────────────────────────────────────

    public static String requireText(TextField field, String fieldName) {
        String val = field.getText().trim();
        if (val.isEmpty()) throw new IllegalArgumentException(fieldName + " cannot be empty.");
        return val;
    }

    public static double requireDouble(TextField field, String fieldName) {
        try {
            return Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }

    public static int requireInt(TextField field, String fieldName) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    public static Stage showError(String message) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setResizable(false);

        Label titleLabel = new Label(message);
        titleLabel.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: black;");
        titleLabel.setWrapText(true);
        titleLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        titleLabel.setMaxWidth(Region.USE_PREF_SIZE);
        titleLabel.setMaxHeight(Region.USE_PREF_SIZE);

        Button closeBtn = CustomComponents.generateButton("OK");
        closeBtn.setOnAction(e -> {
            popup.close();
        });

        VBox layout = new VBox(20, titleLabel, closeBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30, 40, 30, 40));
        layout.setStyle("-fx-background-color: white;");

        popup.setScene(new Scene(layout, 370, 170));
        return popup;
    }

    public static Button generateButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #3B82F6; -fx-text-fill: white; " +
                "-fx-background-radius: 20; -fx-font-weight: bold; -fx-padding: 10 20; -fx-font-size: 16px;" +
                " -fx-cursor: hand;");
        return btn;
    }

    public static Label generateLabel(String text) {
        Label title = new Label(text);
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: black;");
        return title;
    }

    public static Button generateBigButton(String text) {
        Button bigBtn = new Button(text);
        bigBtn.setStyle(
                "-fx-background-color: #3B82F6; -fx-text-fill: white; -fx-font-size: 16px;" +
                        "-fx-background-radius: 15; -fx-font-weight: bold; -fx-padding: 14 0; -fx-cursor: hand;");
        bigBtn.setMaxWidth(Double.MAX_VALUE);
        return bigBtn;
    }

    public static Stage generatePopUp(String title, Button leftBtn, Button rightBtn) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setResizable(false);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: black;");
        titleLabel.setWrapText(true);
        titleLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        HBox btnRow = new HBox(15, leftBtn, rightBtn);
        btnRow.setAlignment(Pos.CENTER);

        VBox layout = new VBox(20, titleLabel, btnRow);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30, 40, 30, 40));
        layout.setStyle("-fx-background-color: white;");

        popup.setScene(new Scene(layout, 370, 170));
        return popup;
    }
}
