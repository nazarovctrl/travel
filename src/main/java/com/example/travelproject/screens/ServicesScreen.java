package com.example.travelproject.screens;

import com.example.travelproject.core.DataManager;
import com.example.travelproject.core.model.*;
import com.example.travelproject.core.ui.CustomComponents;
import com.example.travelproject.core.ui.SwitchButton;
import com.example.travelproject.Main;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ServicesScreen extends BorderPane {

    private String serviceType;

    public ServicesScreen(Stage stage, String serviceType) {
        setServiceType(serviceType);
        // 1. Screen Setup
        this.setPrefSize(800, 600);
        this.setStyle("-fx-background-color: white;");

        List<Tour> toursList = DataManager.getToursList(); //    both are loaded because
        List<Hotel> hotelsList = DataManager.getHotelsList(); // when the "save" combination is pressed, whole services.json is overwritten
        // if we load it in condition blocks, then the other type of service may not be saved

        StackPane header = new StackPane();
        header.setPadding(new Insets(20, 50, 10, 50));

        Label title = CustomComponents.generateLabel(isHotel() ? "Hotels" : "Tours");

        Button newServiceBtn = CustomComponents.generateButton(isHotel() ? "+  Hotel" : "+  Tour");

        newServiceBtn.setOnAction(e -> {
            NewServiceScreen newService = new NewServiceScreen(stage, getServiceType());
            stage.getScene().setRoot(newService);
        });

        Button backBtn = CustomComponents.generateButton("←  Back");

        backBtn.setOnAction(e -> {
            saveServicesList(hotelsList, toursList);
            MainScreen mainScreen = new MainScreen(stage);
            stage.getScene().setRoot(mainScreen);
        });

        StackPane.setAlignment(title, Pos.CENTER);
        StackPane.setAlignment(newServiceBtn, Pos.CENTER_RIGHT);
        StackPane.setAlignment(backBtn, Pos.CENTER_LEFT);

        header.getChildren().addAll(backBtn, title, newServiceBtn);
        this.setTop(header);


        VBox cardContainer = new VBox(25);
        cardContainer.setPadding(new Insets(20, 30, 20, 50));
        cardContainer.setAlignment(Pos.TOP_CENTER);
        cardContainer.setStyle("-fx-background-color: white;");

        if (isHotel()) {
            for (Hotel hotel : hotelsList) {
                cardContainer.getChildren().add(ServiceCard(hotel));
            }
        }

        else {
            for (Tour tour : toursList) {
                cardContainer.getChildren().add(ServiceCard(tour));
            }
        }

        ScrollPane scrollPane = new ScrollPane(cardContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: transparent; -fx-border-color: transparent;");

        Main.scene.setOnKeyPressed(e -> {
            if (e.isControlDown() && e.getCode() == KeyCode.S) {
                saveServicesList(hotelsList, toursList);
            }
        });

        this.setCenter(scrollPane);
    }

    /**
     * Internal Component representing a single Hotel/Tour card.
     */
    private HBox ServiceCard (Service service) {

        HBox card = new HBox(20);
        card.setSpacing(20);
        card.setPadding(new Insets(25));
        card.setMaxWidth(700);
        card.setMaxHeight(250);
        card.setAlignment(Pos.CENTER_LEFT);

        // Matches the yellow background and rounded corners from your sketch
        card.setStyle("-fx-background-color: #F8DA5B; -fx-background-radius: 30;");

        // --- Text Content (Name, Description, Rating) ---
        VBox info = new VBox(10);
        info.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label name = new Label(service.getName());
        name.setStyle("-fx-font-size: 25px; -fx-font-weight: bold;");
        name.setWrapText(true);

        Label description = new Label(service.getNote());
        description.setStyle("-fx-font-size: 18px; -fx-text-fill: #444;");
        description.setMaxWidth(370);
        description.setWrapText(true);

        info.getChildren().addAll(name, description);

        if (service.getServiceID().startsWith("HTL")) {
            int hotelRating = ((Hotel) service).getRating();
            String stars = "★".repeat(hotelRating) + "☆".repeat(5 - hotelRating);
            Label rating = new Label(stars);
            rating.setStyle("-fx-font-size: 22px; -fx-text-fill: #3B82F6;");

            info.getChildren().add(rating);
        }

        // --- Right Side Actions (Toggle + Price Button) ---
        VBox actions = new VBox(33);
        actions.setAlignment(Pos.CENTER_RIGHT);

        // Toggle switch placeholder
        SwitchButton statusSwitch = new SwitchButton();
        statusSwitch.setPrefSize(60, 30);
        statusSwitch.setStyle("-fx-background-radius: 30;");
        statusSwitch.switchedOnProperty().set(service.getActive());
        statusSwitch.switchedOnProperty().addListener((obs, oldVal, newVal) -> {
            service.setActive(newVal);
        });
        actions.getChildren().addAll(statusSwitch);
        card.getChildren().addAll(info, actions);

        return card;
    }

    public void saveServicesList(List<Hotel> hotelsList, List<Tour> toursList) {
        // objects in hotelsList and toursList are the same as in DataManager so we just save it
        DataManager.saveServices();
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public boolean isTour() {
        return serviceType.equalsIgnoreCase("tour");
    }

    public boolean isHotel() {
        return serviceType.equalsIgnoreCase("hotel");
    }
}