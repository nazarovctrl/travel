package com.example.travelproject.screens;

import com.example.travelproject.core.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class NewBookingScreen extends BorderPane {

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

        // Tour-only: Location From, options = start cities of active tours
        ComboBox<String> locationFromBox = null;
        if (isTour()) {
            locationFromBox = CustomComponents.createComboBox();
            locationFromBox.getItems().addAll(tourStartCities());
            form.getChildren().addAll(
                    CustomComponents.fieldLabel("Location From"), locationFromBox);
        }

        // Location To, options = locations of active hotels / tours
        ComboBox<String> locationToBox = CustomComponents.createComboBox();
        if (isHotel()) {
            locationToBox.getItems().addAll(destinations(null));
        } else {
            locationToBox.setPromptText("Select Location From first…");
        }

        DatePicker dateFromPicker = CustomComponents.createDatePicker("Pick a date", LocalDate.now(), null);
        DatePicker dateToPicker   = CustomComponents.createDatePicker("Pick a date", LocalDate.now().plusDays(1), null);
        // Date To must be after Date From
        dateFromPicker.valueProperty().addListener((obs, oldDate, newDate) -> {
            if (newDate == null) return;
            CustomComponents.limitDates(dateToPicker, newDate.plusDays(1), null);
            if (dateToPicker.getValue() != null && !dateToPicker.getValue().isAfter(newDate)) {
                dateToPicker.setValue(null);
            }
        });

        // 1 .. biggest capacity we have, it gets smaller when a location is chosen
        Spinner<Integer> clientsSpinner = new Spinner<>(1, Math.max(1, maxPlaces(null, null)), 1);
        clientsSpinner.setEditable(true);
        clientsSpinner.setMaxWidth(Double.MAX_VALUE);
        clientsSpinner.setStyle(CustomComponents.comboStyle());
        Label placesHint = new Label();
        placesHint.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7280;");
        updatePlaces(clientsSpinner, placesHint, maxPlaces(null, null));

        final ComboBox<String> fromBox = locationFromBox;
        if (isTour()) {
            fromBox.valueProperty().addListener((obs, oldCity, newCity) -> {
                locationToBox.getItems().setAll(destinations(newCity));
                locationToBox.setValue(null);
                locationToBox.setPromptText("Select…");
                updatePlaces(clientsSpinner, placesHint, maxPlaces(newCity, null));
            });
        }
        locationToBox.valueProperty().addListener((obs, oldLoc, newLoc) -> {
            String from = fromBox == null ? null : fromBox.getValue();
            updatePlaces(clientsSpinner, placesHint, maxPlaces(from, newLoc));
        });

        form.getChildren().addAll(
                CustomComponents.fieldLabel(isHotel() ? "Location" : "Location To"), locationToBox,
                CustomComponents.fieldLabel("Date From"),          dateFromPicker,
                CustomComponents.fieldLabel("Date To"),            dateToPicker,
                CustomComponents.fieldLabel("Number of Clients"),  clientsSpinner, placesHint
        );

        // only sales managers can make a booking
        ComboBox<SalesManager> managerBox = new ComboBox<>();
        managerBox.setPromptText("Select…");
        managerBox.setStyle(CustomComponents.comboStyle());
        managerBox.setMaxWidth(Double.MAX_VALUE);
        for (Employee employee : DataManager.getEmployeesList()) {
            if (employee instanceof SalesManager) {
                managerBox.getItems().add((SalesManager) employee);
            }
        }
        managerBox.setConverter(new StringConverter<SalesManager>() {
            public String toString(SalesManager m) {
                return m == null ? "" : m.getName() + " (" + m.getId() + ")";
            }

            public SalesManager fromString(String text) {
                return null;
            }
        });

        form.getChildren().addAll(
                CustomComponents.fieldLabel("Sales Manager"), managerBox
        );

        Button searchBtn = CustomComponents.generateBigButton("SEARCH " + (isHotel() ? "HOTEL" : "TOUR"));
        VBox.setMargin(searchBtn, new Insets(20, 0, 0, 0));

        searchBtn.setOnAction(e -> {
            try {
                String locationFrom = null;
                if (isTour()) {
                    locationFrom = requireChoice(fromBox.getValue(), "Location From");
                }
                String locationTo  = requireChoice(locationToBox.getValue(), isHotel() ? "Location" : "Location To");
                LocalDate dateFrom = requireChoice(dateFromPicker.getValue(), "Date From");
                LocalDate dateTo   = requireChoice(dateToPicker.getValue(), "Date To");
                int clientsNum     = readClients(clientsSpinner);
                SalesManager manager = requireChoice(managerBox.getValue(), "Sales Manager");

                if (!dateTo.isAfter(dateFrom))
                    throw new IllegalArgumentException("Date To must be after Date From.");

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

    // distinct start cities of active tours, sorted
    private TreeSet<String> tourStartCities() {
        TreeSet<String> cities = new TreeSet<>();
        for (Tour t : DataManager.getToursList()) {
            if (t.getActive() && t.getStartLocation() != null) cities.add(t.getStartLocation());
        }
        return cities;
    }

    // distinct locations of active services. for tours only the ones leaving from "from"
    private TreeSet<String> destinations(String from) {
        TreeSet<String> places = new TreeSet<>();
        if (isHotel()) {
            for (Hotel h : DataManager.getHotelsList()) {
                if (h.getActive()) places.add(h.getLocation());
            }
        } else {
            for (Tour t : DataManager.getToursList()) {
                if (t.getActive() && (from == null || from.equalsIgnoreCase(t.getStartLocation()))) {
                    places.add(t.getLocation());
                }
            }
        }
        return places;
    }

    // biggest group we can take for this from/to, null means any
    private int maxPlaces(String from, String to) {
        int max = 0;
        if (isHotel()) {
            for (Hotel h : DataManager.getHotelsList()) {
                if (h.getActive() && (to == null || to.equals(h.getLocation()))) {
                    max = Math.max(max, h.getCapacity());
                }
            }
        } else {
            for (Tour t : DataManager.getToursList()) {
                if (!t.getActive()) continue;
                if (from != null && !from.equalsIgnoreCase(t.getStartLocation())) continue;
                if (to != null && !to.equals(t.getLocation())) continue;
                int places = t.getCapacity();
                if (t.isHotelIncluded()) {
                    Hotel h = t.getHotel();
                    places = (h == null) ? 0 : Math.min(places, h.getCapacity());
                }
                max = Math.max(max, places);
            }
        }
        return max;
    }

    private void updatePlaces(Spinner<Integer> spinner, Label hint, int max) {
        int limit = Math.max(1, max);
        SpinnerValueFactory.IntegerSpinnerValueFactory factory =
                (SpinnerValueFactory.IntegerSpinnerValueFactory) spinner.getValueFactory();
        factory.setMax(limit);
        if (factory.getValue() > limit) factory.setValue(limit);
        hint.setText("Up to " + max + " clients");
    }

    // the spinner text can be typed, so we read and check it ourselves
    private int readClients(Spinner<Integer> spinner) {
        SpinnerValueFactory.IntegerSpinnerValueFactory factory =
                (SpinnerValueFactory.IntegerSpinnerValueFactory) spinner.getValueFactory();
        int clients;
        try {
            clients = Integer.parseInt(spinner.getEditor().getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Number of Clients must be a whole number.");
        }
        if (clients < 1 || clients > factory.getMax())
            throw new IllegalArgumentException("Number of Clients must be between 1 and " + factory.getMax() + ".");
        factory.setValue(clients);
        return clients;
    }

    private <T> T requireChoice(T value, String fieldName) {
        if (value == null) throw new IllegalArgumentException("Please select " + fieldName + ".");
        return value;
    }

    public boolean isHotel() { return serviceType.equalsIgnoreCase("hotel"); }
    public boolean isTour()  { return serviceType.equalsIgnoreCase("tour");  }
}
