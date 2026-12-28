package com.example.travelproject.screens;

import com.example.travelproject.core.DataManager;
import com.example.travelproject.core.model.*;
import com.example.travelproject.core.ui.CustomComponents;
import com.example.travelproject.core.ui.SwitchButton;
import com.example.travelproject.Main;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class NewServiceScreen extends BorderPane {

    private final String serviceType;

    public NewServiceScreen(Stage stage, String serviceType) {
        this.serviceType = serviceType;
        this.setPrefSize(800, 600);
        this.setStyle("-fx-background-color: white;");

        // ── Header ────────────────────────────────────────────────────────────
        StackPane header = new StackPane();
        header.setPadding(new Insets(20, 50, 10, 50));

        Label title = CustomComponents.generateLabel(isHotel() ? "New Hotel" : "New Tour");

        Button backBtn = CustomComponents.generateButton("←  Back");
        backBtn.setOnAction(e -> stage.getScene().setRoot(new ServicesScreen(stage, serviceType)));

        StackPane.setAlignment(title, Pos.CENTER);
        StackPane.setAlignment(backBtn, Pos.CENTER_LEFT);
        header.getChildren().addAll(backBtn, title);
        this.setTop(header);

        // ── Form container ────────────────────────────────────────────────────
        VBox form = new VBox(8);
        form.setPadding(new Insets(0, 40, 30, 40));
        form.setAlignment(Pos.TOP_LEFT);

        // ── Universal fields ──────────────────────────────────────────────────
        TextField nameField        = CustomComponents.createTextField("e.g. Raffles Hotel");
        TextField priceField       = CustomComponents.createTextField("e.g. 700");
        TextField costField        = CustomComponents.createTextField("e.g. 550");
        TextField locationField    = CustomComponents.createTextField("e.g. Singapore");
        ComboBox<String> breakfastBox = CustomComponents.createComboBox("Yes", "No");
        TextField capacityField    = CustomComponents.createTextField("e.g. 45");
        TextArea noteArea         = CustomComponents.createTextArea("Short description of the service…");
        TextField managerIdField   = CustomComponents.createTextField("e.g. EM-0");

        // Active toggle (on by default)
        SwitchButton activeSwitch = new SwitchButton();
        activeSwitch.switchedOnProperty().set(true);

        form.getChildren().addAll(
                CustomComponents.fieldLabel("Name"), nameField,
                CustomComponents.fieldLabel("Price (USD)"),priceField,
                CustomComponents.fieldLabel("Cost (USD)"),costField,
                CustomComponents.fieldLabel("Location"),locationField,
                CustomComponents.fieldLabel("Is Breakfast Included?"),breakfastBox,
                CustomComponents.fieldLabel("Capacity"),capacityField,
                CustomComponents.fieldLabel("Note"),noteArea,
                CustomComponents.toggleRow("Active",activeSwitch),
                CustomComponents.fieldLabel("Manager ID"),managerIdField
        );

        // ── Hotel-specific fields ─────────────────────────────────────────────
        ComboBox<String> ratingBox       = null;
        ComboBox<String> allInclusiveBox = null;

        if (isHotel()) {
            ratingBox       = CustomComponents.createComboBox("1★", "2★", "3★", "4★", "5★");
            allInclusiveBox = CustomComponents.createComboBox("Yes", "No");

            form.getChildren().addAll(
                    CustomComponents.sectionDivider("Hotel Details"),
                    CustomComponents.fieldLabel("Rating"),          ratingBox,
                    CustomComponents.fieldLabel("Is All Inclusive?"), allInclusiveBox
            );
        }

        // ── Tour-specific fields ──────────────────────────────────────────────
        TextField      startLocationField = null;
        TextField      roadDurationField  = null;
        TextField      transfersField     = null;
        ComboBox<String> transportBox     = null;
        ComboBox<String> hotelIncludedBox = null;
        ComboBox<String> hotelBox         = null;

        if (isTour()) {
            startLocationField = CustomComponents.createTextField("e.g. Tashkent");
            roadDurationField  = CustomComponents.createTextField("e.g. 12  (hours)");
            transfersField     = CustomComponents.createTextField("e.g. 1");
            transportBox       = CustomComponents.createComboBox("Yes", "No");
            hotelIncludedBox   = CustomComponents.createComboBox("Yes", "No");

            // Hotel dropdown – populated from current list
            hotelBox = new ComboBox<>();
            hotelBox.setPromptText("Select hotel…");
            hotelBox.setMaxWidth(Double.MAX_VALUE);
            hotelBox.setStyle(CustomComponents.comboStyle());
            for (Hotel h : DataManager.getHotelsList()) {
                hotelBox.getItems().add(h.getName() + "  |  " + h.getRating() + "★");
            }

            form.getChildren().addAll(
                    CustomComponents.sectionDivider("Tour Details"),
                    CustomComponents.fieldLabel("Start Location"),        startLocationField,
                    CustomComponents.fieldLabel("Road Duration (hours)"), roadDurationField,
                    CustomComponents.fieldLabel("Number of Transfers"),   transfersField,
                    CustomComponents.fieldLabel("Is Transport Included?"), transportBox,
                    CustomComponents.fieldLabel("Is Hotel Included?"),    hotelIncludedBox,
                    CustomComponents.fieldLabel("Hotel"),                 hotelBox
            );
        }

        // ── Create button ─────────────────────────────────────────────────────
        Button createBtn = CustomComponents.generateBigButton(isHotel() ? "＋  Create Hotel" : "＋  Create Tour");
        VBox.setMargin(createBtn, new Insets(20, 0, 0, 0));

        // Capture as effectively-final for the lambda
        final ComboBox<String> fRatingBox       = ratingBox;
        final ComboBox<String> fAllInclusiveBox = allInclusiveBox;
        final TextField        fStartLocation   = startLocationField;
        final TextField        fRoadDuration    = roadDurationField;
        final TextField        fTransfers       = transfersField;
        final ComboBox<String> fTransportBox    = transportBox;
        final ComboBox<String> fHotelIncludedBox= hotelIncludedBox;
        final ComboBox<String> fHotelBox        = hotelBox;

        createBtn.setOnAction(e -> {
            try {
                // -- Collect universal values --
                String name     = CustomComponents.requireText(nameField,     "Name");
                double price    = CustomComponents.requireDouble(priceField,  "Price");
                double cost     = CustomComponents.requireDouble(costField,   "Cost");
                String location = CustomComponents.requireText(locationField, "Location");
                boolean breakfast = "Yes".equals(breakfastBox.getValue());
                int capacity    = CustomComponents.requireInt(capacityField,  "Capacity");
                String note     = noteArea.getText().trim();
                boolean active  = activeSwitch.switchedOnProperty().get();
                String managerID= CustomComponents.requireText(managerIdField,"Manager ID");

                Service newService;

                if (isHotel()) {
                    if (fRatingBox.getValue() == null)
                        throw new IllegalArgumentException("Please select a Rating.");
                    if (fAllInclusiveBox.getValue() == null)
                        throw new IllegalArgumentException("Please select Is All Inclusive.");

                    int rating       = Integer.parseInt(fRatingBox.getValue().replace("★", "").trim());
                    boolean allInc   = "Yes".equals(fAllInclusiveBox.getValue());

                    Hotel hotel = new Hotel(name, price, cost, location, breakfast,
                            active, capacity, rating, note, managerID);
                    hotel.setIsAllInclusive(allInc);
                    newService = hotel;

                } else {
                    String startLoc  = CustomComponents.requireText(fStartLocation,  "Start Location");
                    int    roadDur   = CustomComponents.requireInt(fRoadDuration,     "Road Duration");
                    int    transfers = CustomComponents.requireInt(fTransfers,        "Number of Transfers");

                    if (fTransportBox.getValue()    == null) throw new IllegalArgumentException("Please select Is Transport Included.");
                    if (fHotelIncludedBox.getValue()== null) throw new IllegalArgumentException("Please select Is Hotel Included.");

                    boolean transport    = "Yes".equals(fTransportBox.getValue());
                    boolean hotelInc     = "Yes".equals(fHotelIncludedBox.getValue());

                    // Parse selected hotel from "Name  |  HTL-X" format
                    Hotel selectedHotel = null;
                    if (fHotelBox.getValue() != null) {
                        String raw     = fHotelBox.getValue();
                        String hotelName = raw.substring(0, raw.lastIndexOf('|')).trim();
                        selectedHotel  = (Hotel) DataManager.getServiceByName(hotelName);
                    }

                    newService = new Tour(name, price, cost, location, active,
                            startLoc, roadDur, transfers, capacity,
                            transport, hotelInc,
                            breakfast, note, managerID, selectedHotel.getServiceID());
                }

                // first in the list, saved and announced to clients by SMS
                DataManager.addNewService(newService);
                Service.TOTAL_SERVICES_NUM++;
                // Return to the services list
                stage.getScene().setRoot(new ServicesScreen(stage, serviceType));

            } catch (IllegalArgumentException ex) {
                CustomComponents.showError(ex.getMessage()).show();
            } catch (Exception ex) {
                ex.printStackTrace();
                CustomComponents.showError("An unexpected error occurred: " + ex.getMessage()).show();
            }
        });

        form.getChildren().add(createBtn);

        // ── Scroll pane (same style as ServicesScreen) ────────────────────────
        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: transparent; -fx-border-color: transparent;");

        this.setCenter(scrollPane);
    }

    public boolean isHotel() { return serviceType.equalsIgnoreCase("hotel"); }
    public boolean isTour()  { return serviceType.equalsIgnoreCase("tour");  }
}