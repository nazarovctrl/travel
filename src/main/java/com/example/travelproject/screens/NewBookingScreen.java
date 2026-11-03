package com.example.travelproject.screens;

import com.example.travelproject.core.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class NewBookingScreen extends BorderPane {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final String serviceType;

    public NewBookingScreen(Stage stage, String serviceType) {
        this.serviceType = serviceType;
        this.setPrefSize(800, 600);
        this.setStyle("-fx-background-color: white;");

        // ── Header ────────────────────────────────────────────────────────────
        StackPane header = new StackPane();
        header.setPadding(new Insets(20, 50, 10, 50));

        Label title = CustomComponents.generateLabel("New " + (isHotel() ? "Hotel" : "Tour") + " Booking");

        Button backBtn = CustomComponents.generateButton("← Back");
        backBtn.setOnAction(e -> stage.getScene().setRoot(new MainScreen(stage)));

        StackPane.setAlignment(title, Pos.CENTER);
        StackPane.setAlignment(backBtn, Pos.CENTER_LEFT);
        header.getChildren().addAll(backBtn, title);
        this.setTop(header);

        // ── Form ──────────────────────────────────────────────────────────────
        VBox form = new VBox(8);
        form.setPadding(new Insets(20, 80, 40, 80));
        form.setAlignment(Pos.TOP_LEFT);

        // Tour-only: Location From
        TextField locationFromField = null;
        if (isTour()) {
            locationFromField = CustomComponents.createTextField("e.g. Tashkent");
            form.getChildren().addAll(
                    CustomComponents.fieldLabel("Location From"), locationFromField);
        }

        TextField locationToField = CustomComponents.createTextField(isHotel() ? "e.g. Dubai, UAE" : "e.g. Maldives");
        TextField dateFromField    = CustomComponents.createTextField("dd/MM/yyyy");
        TextField dateToField      = CustomComponents.createTextField("dd/MM/yyyy");
        TextField clientsField     = CustomComponents.createTextField("e.g. 2");

        form.getChildren().addAll(
                CustomComponents.fieldLabel(isHotel() ? "Location" : "Location To"), locationToField,
                CustomComponents.fieldLabel("Date From"),          dateFromField,
                CustomComponents.fieldLabel("Date To"),            dateToField,
                CustomComponents.fieldLabel("Number of Clients"),  clientsField
        );

        Label salesManagerID = CustomComponents.fieldLabel("Sales Manager ID");
        TextField managerTextField = CustomComponents.createTextField("e.g. EM-0");

        form.getChildren().addAll(
                salesManagerID, managerTextField
        );

        Button searchBtn = CustomComponents.generateBigButton("SEARCH " + (isHotel() ? "HOTEL" : "TOUR"));
        VBox.setMargin(searchBtn, new Insets(20, 0, 0, 0));

        final TextField fLocationFrom = locationFromField;

        searchBtn.setOnAction(e -> {
            try {
                String locationTo = CustomComponents.requireText(locationToField,
                        isHotel() ? "Location" : "Location To");
                LocalDate dateFrom = parseDate(dateFromField, "Date From");
                LocalDate dateTo   = parseDate(dateToField,   "Date To");
                int clientsNum     = CustomComponents.requireInt(clientsField, "Number of Clients");
                String managerID = CustomComponents.requireText(managerTextField, "Manager ID");

                if (clientsNum <= 0)
                    throw new IllegalArgumentException("Clients number must be at least 1.");
                if (!dateTo.isAfter(dateFrom))
                    throw new IllegalArgumentException("Date To must be after Date From.");

                String locationFrom = null;
                if (isTour()) {
                    locationFrom = CustomComponents.requireText(fLocationFrom, "Location From");
                }

                SalesManager manager = (SalesManager) DataManager.getEmployeeByID(managerID);

                if (manager != null) {

                    List<Service> results = searchServices(locationFrom, locationTo, clientsNum);

                    if (results.isEmpty()) {
                        Button tryAgainBtn = CustomComponents.generateButton("Try Again");
                        Button homeBtn = CustomComponents.generateButton("Home");
                        Stage popup = CustomComponents.generatePopUp(
                                "No suitable " + serviceType + "s available.", tryAgainBtn, homeBtn);
                        tryAgainBtn.setOnAction(ev -> popup.close());
                        homeBtn.setOnAction(ev -> {
                            popup.close();
                            stage.getScene().setRoot(new MainScreen(stage));
                        });
                        popup.show();
                    } else {
                        stage.getScene().setRoot(new SuitableServicesScreen(
                                stage, serviceType, results, dateFrom, dateTo, clientsNum, manager));
                    }
                }
                else {
                    CustomComponents.showError("No Sales Manager with ID \"" + managerID + "\" found").show();
                }
            } catch (IllegalArgumentException ex) {
                CustomComponents.showError(ex.getMessage()).show();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        form.getChildren().add(searchBtn);

        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: transparent; -fx-border-color: transparent;");
        this.setCenter(scrollPane);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private List<Service> searchServices(String locationFrom, String locationTo, int clientsNum) throws IOException {
        List<Service> results = new ArrayList<>();
        if (isHotel()) {
            for (Hotel h : DataManager.getHotelsList()) {
                if (h.getLocation().toLowerCase().contains(locationTo.toLowerCase()) && h.isAvailable(clientsNum) && h.getActive()) results.add(h);
            }
        } else {
            for (Tour t : DataManager.getToursList()) {
                boolean fromMatch = t.getStartLocation().toLowerCase().contains(locationFrom.toLowerCase());
                boolean toMatch   = t.getLocation().toLowerCase().contains(locationTo.toLowerCase());
                if (fromMatch && toMatch && t.isAvailable(clientsNum) && t.getActive()) results.add(t);
            }
        }
        return results;
    }

    private LocalDate parseDate(TextField field, String fieldName) {
        try {
            return LocalDate.parse(field.getText().trim(), DATE_FMT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " must be in dd/MM/yyyy format.");
        }
    }

    public boolean isHotel() { return serviceType.equalsIgnoreCase("hotel"); }
    public boolean isTour()  { return serviceType.equalsIgnoreCase("tour");  }
}
