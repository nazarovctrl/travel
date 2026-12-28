package com.example.travelproject.screens;

import com.example.travelproject.core.DataManager;
import com.example.travelproject.core.model.Booking;
import com.example.travelproject.core.ui.CustomComponents;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;


public class ServiceOverviewScreen extends BorderPane {

    public ServiceOverviewScreen(Stage stage, Booking booking) {
        this.setPrefSize(800, 600);
        this.setStyle("-fx-background-color: white;");

        // ── Header ────────────────────────────────────────────────────────────
        StackPane header = new StackPane();
        header.setPadding(new Insets(20, 50, 10, 50));

        // Title: Hotel "Burj Al Arab" or Tour "Maldives All Inclusive"
        String capitalised = booking.getService().serviceType();
        Label title = CustomComponents.generateLabel(capitalised + " \"" + booking.getService().getName() + "\"");
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: black;");

        Button backBtn = CustomComponents.generateButton("← Home");
        backBtn.setOnAction(e -> stage.getScene().setRoot(new MainScreen(stage)));

        StackPane.setAlignment(title, Pos.CENTER);
        StackPane.setAlignment(backBtn, Pos.CENTER_LEFT);
        header.getChildren().addAll(backBtn, title);
        this.setTop(header);

        // ── Body ──────────────────────────────────────────────────────────────
        VBox body = new VBox(20);
        body.setPadding(new Insets(20, 80, 40, 80));
        body.setAlignment(Pos.TOP_LEFT);

        // Description via toString()
        Label description = new Label(booking.getService().toString());
        description.setStyle("-fx-font-size: 14px; -fx-text-fill: #374151; " +
                "-fx-background-color: #F3F4F6; -fx-background-radius: 12; -fx-padding: 16;");
        description.setWrapText(true);
        description.setMaxWidth(Double.MAX_VALUE);

        // Book big button
        Button bookBtn = CustomComponents.generateBigButton("Book for " + booking.getService().getPrice() + "$");
        VBox.setMargin(bookBtn, new Insets(10, 0, 0, 0));
        bookBtn.setOnAction(e -> stage.getScene().setRoot(
                new BookServiceScreen(stage, booking)));

        // when this service already has bookings (BusyPeriods stack)
        String periods = DataManager.busyPeriodsOf(booking.getService());
        Label busyLabel = new Label("no bookings".equals(periods)
                ? "No upcoming bookings yet." : "Already has bookings in: " + periods);
        busyLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6B7280;");
        busyLabel.setWrapText(true);

        Label priceLabel = new Label();
        try {
            priceLabel.setText(DataManager.priceNeighboursOf(booking.getService(), booking.getClientsNumber()));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        priceLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6B7280;");
        priceLabel.setWrapText(true);

        body.getChildren().addAll(description, priceLabel, busyLabel, bookBtn);

        ScrollPane scrollPane = new ScrollPane(body);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: transparent; -fx-border-color: transparent;");
        this.setCenter(scrollPane);
    }
}