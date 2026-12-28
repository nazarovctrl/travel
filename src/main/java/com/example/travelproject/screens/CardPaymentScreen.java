package com.example.travelproject.screens;

import com.example.travelproject.core.DataManager;
import com.example.travelproject.core.booking.AttemptLimiter;
import com.example.travelproject.core.model.Booking;
import com.example.travelproject.core.ui.CustomComponents;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

public class CardPaymentScreen extends BorderPane {

    public CardPaymentScreen(Stage stage, Booking booking) {
        this.setPrefSize(800, 600);
        this.setStyle("-fx-background-color: white;");

        // ── Header ────────────────────────────────────────────────────────────
        StackPane header = new StackPane();
        header.setPadding(new Insets(20, 50, 10, 50));

        Label title = CustomComponents.generateLabel("Confirm Purchase");

        Button backBtn = CustomComponents.generateButton("← Home");
        backBtn.setOnAction(e -> stage.getScene().setRoot(new MainScreen(stage)));

        StackPane.setAlignment(title, Pos.CENTER);
        StackPane.setAlignment(backBtn, Pos.CENTER_LEFT);
        header.getChildren().addAll(backBtn, title);
        this.setTop(header);

        // ── Form ──────────────────────────────────────────────────────────────
        VBox form = new VBox(8);
        form.setPadding(new Insets(30, 120, 40, 120));
        form.setAlignment(Pos.TOP_LEFT);

        TextField cardOwnerField  = CustomComponents.createTextField("Full name on card");
        TextField cardNumberField = CustomComponents.createTextField("1234 5678 9012 3456");
        TextField cvvField        = CustomComponents.createTextField("123");
        TextField expiryField     = CustomComponents.createTextField("MM/YY");

        form.getChildren().addAll(
                CustomComponents.fieldLabel("Card Owner"),   cardOwnerField,
                CustomComponents.fieldLabel("Card Number"),  cardNumberField,
                CustomComponents.fieldLabel("CVV"),          cvvField,
                CustomComponents.fieldLabel("Expiry Date (MM/YY)"), expiryField
        );

        Button confirmBtn = CustomComponents.generateBigButton("CONFIRM");
        VBox.setMargin(confirmBtn, new Insets(24, 0, 0, 0));

        confirmBtn.setOnAction(e -> {
            AttemptLimiter limiter = DataManager.getCardLimiter();
            LocalDateTime now = LocalDateTime.now();
            if (limiter.isBlocked(now)) {
                CustomComponents.showError("Too many wrong card payments. Try again in "
                        + limiter.minutesLeft(now) + " min or pay in cash.").show();
                return;
            }
            if (limiter.secondsToWait(now) > 0) {
                CustomComponents.showError("Please wait " + limiter.secondsToWait(now) + " seconds before trying again.").show();
                return;
            }
            try {
                validateCardOwner(cardOwnerField);
                validateCardNumber(cardNumberField);
                validateCVV(cvvField);
                validateExpiry(expiryField);
                limiter.reset();
                BookServiceScreen.showRatingPopup(booking);
                stage.getScene().setRoot(new PaymentConfirmScreen(
                        stage, booking));

            } catch (IllegalArgumentException ex) {
                limiter.recordFailure(now);
                CustomComponents.showError(ex.getMessage() + "\nWrong attempt " + limiter.failureCount(now)
                        + " of " + limiter.getMaxFailures() + ".").show();
            }
        });

        form.getChildren().add(confirmBtn);

        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: transparent; -fx-border-color: transparent;");
        this.setCenter(scrollPane);
    }

    // ── Validation ────────────────────────────────────────────────────────────

    private void validateCardOwner(TextField field) {
        String val = field.getText().trim();
        if (val.isEmpty()) throw new IllegalArgumentException("Card Owner cannot be empty.");
        if (!val.matches("[a-zA-Z ]+"))
            throw new IllegalArgumentException("Card Owner must contain letters only.");
    }

    private void validateCardNumber(TextField field) {
        String digits = field.getText().replaceAll("\\s", "");
        if (!digits.matches("\\d{16}"))
            throw new IllegalArgumentException("Card Number must be exactly 16 digits.");
    }

    private void validateCVV(TextField field) {
        if (!field.getText().trim().matches("\\d{3,4}"))
            throw new IllegalArgumentException("CVV must be 3 or 4 digits.");
    }

    private void validateExpiry(TextField field) {
        String val = field.getText().trim();
        if (!Pattern.matches("(0[1-9]|1[0-2])/\\d{2}", val))
            throw new IllegalArgumentException("Expiry Date must be in MM/YY format.");

        // Check not in the past
        String[] parts = val.split("/");
        int month = Integer.parseInt(parts[0]);
        int year  = 2000 + Integer.parseInt(parts[1]);
        LocalDate expiry = LocalDate.of(year, month, 1).plusMonths(1).minusDays(1);
        if (expiry.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Card has expired.");
    }
}