package com.example.travelproject.screens;

import com.example.travelproject.core.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SuitableServicesScreen extends BorderPane {

    public SuitableServicesScreen(Stage stage, String serviceType, List<Service> services,
                                  LocalDate dateFrom, LocalDate dateTo, int clientsNum, SalesManager manager) throws IOException {
        this.setPrefSize(800, 600);
        this.setStyle("-fx-background-color: white;");

        // ── Header ────────────────────────────────────────────────────────────
        StackPane header = new StackPane();
        header.setPadding(new Insets(20, 50, 10, 50));

        Label title = CustomComponents.generateLabel(
                "Suitable " + (serviceType.equalsIgnoreCase("hotel") ? "Hotels" : "Tours"));

        Button backBtn = CustomComponents.generateButton("← Back");
        backBtn.setOnAction(e -> stage.getScene().setRoot(new NewBookingScreen(stage, serviceType)));

        StackPane.setAlignment(title, Pos.CENTER);
        StackPane.setAlignment(backBtn, Pos.CENTER_LEFT);
        header.getChildren().addAll(backBtn, title);
        this.setTop(header);

        // ── Cards ─────────────────────────────────────────────────────────────
        VBox cardContainer = new VBox(25);
        cardContainer.setPadding(new Insets(20, 50, 20, 50));
        cardContainer.setAlignment(Pos.TOP_CENTER);
        cardContainer.setStyle("-fx-background-color: white;");

        for (Service service : services) {
            cardContainer.getChildren().add(
                    buildCard(stage, service, dateFrom, dateTo, clientsNum, manager));
        }

        ScrollPane scrollPane = new ScrollPane(cardContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: transparent; -fx-border-color: transparent;");
        this.setCenter(scrollPane);
    }

    // ── Card builder ──────────────────────────────────────────────────────────

    private HBox buildCard(Stage stage, Service service,
                           LocalDate dateFrom, LocalDate dateTo, int clientsNum, SalesManager manager) throws IOException {
        HBox card = new HBox(20);
        card.setPadding(new Insets(25));
        card.setMaxWidth(700);
        card.setMaxHeight(250);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: #F8DA5B; -fx-background-radius: 30;");

        // Info section
        VBox info = new VBox(10);
        info.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label name = new Label(service.getName());
        name.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        name.setWrapText(true);

        Label desc = new Label(service.getNote());
        desc.setStyle("-fx-font-size: 14px; -fx-text-fill: #444;");
        desc.setMaxWidth(370);
        desc.setWrapText(true);

        info.getChildren().addAll(name, desc);

        if (service instanceof Hotel) {
            int rating = ((Hotel) service).getRating();
            String stars = "★".repeat(rating) + "☆".repeat(5 - rating);
            Label ratingLabel = new Label(stars);
            ratingLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: #3B82F6;");
            info.getChildren().add(ratingLabel);
        }

        // Book button
        Button bookBtn = new Button("Book for " + service.getPrice() + "$");
        bookBtn.setStyle("-fx-background-color: #3B82F6; -fx-text-fill: white; -fx-font-size: 16px;" +
                "-fx-background-radius: 15; -fx-font-weight: bold; -fx-padding: 10 20; -fx-cursor: hand;");

        List<Client> emptyClientsList = new ArrayList<>();
        for (int i = 0; i < clientsNum; i++) {
            emptyClientsList.add(new Client());
        }

        Booking newBooking = new Booking(service, dateFrom, dateTo, emptyClientsList,
                false, manager.getId(), 0);

        bookBtn.setOnAction(e -> stage.getScene().setRoot(
                new ServiceOverviewScreen(stage, newBooking)));

        VBox actions = new VBox();
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.getChildren().add(bookBtn);

        card.getChildren().addAll(info, actions);
        return card;
    }
}