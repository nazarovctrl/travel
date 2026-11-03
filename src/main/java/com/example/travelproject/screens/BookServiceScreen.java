package com.example.travelproject.screens;

import com.example.travelproject.core.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class BookServiceScreen extends BorderPane {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public BookServiceScreen(Stage stage, Booking booking) {
        this.setPrefSize(800, 600);
        this.setStyle("-fx-background-color: white;");

        // ── Header ────────────────────────────────────────────────────────────
        StackPane header = new StackPane();
        header.setPadding(new Insets(20, 50, 10, 50));

        String capitalised = booking.getService().serviceType();
        Label title = CustomComponents.generateLabel("Book " + capitalised + " \"" + booking.getService().getName() + "\"");
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: black;");

        Button backBtn = CustomComponents.generateButton("← Home");
        backBtn.setOnAction(e -> stage.getScene().setRoot(new MainScreen(stage)));

        StackPane.setAlignment(title, Pos.CENTER);
        StackPane.setAlignment(backBtn, Pos.CENTER_LEFT);
        header.getChildren().addAll(backBtn, title);
        this.setTop(header);

        // ── Form ──────────────────────────────────────────────────────────────
        VBox form = new VBox(8);
        form.setPadding(new Insets(10, 80, 40, 80));
        form.setAlignment(Pos.TOP_LEFT);

        // One set of fields per client
        List<TextField> nameFields      = new ArrayList<>();
        List<TextField> dobFields       = new ArrayList<>();
        List<TextField> phoneFields     = new ArrayList<>();
        List<TextField> passportFields  = new ArrayList<>();

        for (int i = 1; i <= booking.getClientsNumber(); i++) {
            form.getChildren().add(CustomComponents.sectionDivider("Client " + i));

            TextField nameField     = CustomComponents.createTextField("Full name");
            TextField dobField      = CustomComponents.createTextField("dd/MM/yyyy");
            TextField phoneField    = CustomComponents.createTextField("e.g. 998901234567");
            TextField passportField = CustomComponents.createTextField("e.g. AD736723");

            form.getChildren().addAll(
                    CustomComponents.fieldLabel("Name"),        nameField,
                    CustomComponents.fieldLabel("Date of Birth"), dobField,
                    CustomComponents.fieldLabel("Phone Number"), phoneField,
                    CustomComponents.fieldLabel("Passport ID"), passportField
            );

            nameFields.add(nameField);
            dobFields.add(dobField);
            phoneFields.add(phoneField);
            passportFields.add(passportField);
        }

        // ── Continue button ───────────────────────────────────────────────────
        Button continueBtn = CustomComponents.generateBigButton("Continue to Payment");
        VBox.setMargin(continueBtn, new Insets(20, 0, 0, 0));

        continueBtn.setOnAction(e -> {
            try {
                List<Client> clientsList = new ArrayList<>();

                for (int i = 0; i < booking.getClientsNumber(); i++) {
                    String name      = CustomComponents.requireText(nameFields.get(i), "Client " + (i + 1) + " Name");
                    LocalDate dob    = parseDate(dobFields.get(i), "Client " + (i + 1) + " Date of Birth");
                    long phone       = parsePhone(phoneFields.get(i), "Client " + (i + 1) + " Phone Number");
                    String passport  = CustomComponents.requireText(passportFields.get(i), "Client " + (i + 1) + " Passport ID");

                    clientsList.add(new Client(name, dob, phone, passport));
                    Client.TOTAL_CLIENTS_NUMBER++;
                }

                // Payment method popup
                Button cashBtn = CustomComponents.generateButton("Cash");
                Button cardBtn = CustomComponents.generateButton("Card");
                Stage payPopup = CustomComponents.generatePopUp("Choose Payment Method", cashBtn, cardBtn);

                booking.setClientsList(clientsList);
                cashBtn.setOnAction(ev -> {
                    payPopup.close();
                    booking.setPaymentCompleted(true);
                    showRatingPopup(booking);
                    stage.getScene().setRoot(new PaymentConfirmScreen(
                            stage, booking));
                });

                cardBtn.setOnAction(ev -> {
                    payPopup.close();
                    booking.setPaymentCompleted(true);
                    stage.getScene().setRoot(new CardPaymentScreen(
                            stage, booking));
                });


                payPopup.show();

            } catch (IllegalArgumentException ex) {
                CustomComponents.showError(ex.getMessage()).show();
            }
        });

        form.getChildren().add(continueBtn);

        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: transparent; -fx-border-color: transparent;");
        this.setCenter(scrollPane);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    public static void showRatingPopup(Booking booking) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setResizable(false);
        popup.setTitle("Rate our service");

        Label title = new Label("Rate our service");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // 5 stars buttons
        HBox stars = new HBox(8);
        stars.setAlignment(Pos.CENTER);

        Label[] starLabels = new Label[5];
        for (int i = 0; i < 5; i++) {
            final int starValue = i + 1;
            Label star = new Label("☆".repeat(5));
            star.setStyle("-fx-font-size: 36px; -fx-text-fill: #F59E0B; -fx-cursor: hand;");

            // Hover: fill stars up to this one
            star.setOnMouseEntered(e -> {
                for (int j = 0; j < 5; j++) {
                    starLabels[j].setText(j < starValue ? "★" : "☆");
                }
            });
            star.setOnMouseExited(e -> {
                for (Label s : starLabels) s.setText("☆");
            });

            // Click: submit rating
            star.setOnMouseClicked(e -> {
                popup.close();
                try {
                    applyInfo(starValue, booking);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            });

            starLabels[i] = star;
            stars.getChildren().add(star);
        }

        VBox layout = new VBox(20, title, stars);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30, 50, 30, 50));
        layout.setStyle("-fx-background-color: white;");

        popup.setScene(new Scene(layout, 320, 180));
        popup.show();
    }

    public static void applyInfo(int serviceRating, Booking booking) throws IOException {
        SalesManager manager = (SalesManager) DataManager.getEmployeeByID(booking.getManagerID());
        // Update booking's service rate
        if (booking != null) {
            booking.setServiceRate(serviceRating);
        }
        else {
            CustomComponents.showError("ERROR: Booking is null");
        }

        int newRating = (manager.getSalesRating() + serviceRating * 20) / manager.getBookingsNumber();
        manager.setSalesRating(newRating);
        int currentBookings = manager.getBookingsNumber();
        manager.setBookingsNumber(++currentBookings);

        try {
            DataManager.updateManager(manager);
            DataManager.addBookingToList(booking);
            DataManager.addClients(booking.getClientsList());
            Booking.TOTAL_BOOKINGS_MADE++;
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }


    private LocalDate parseDate(TextField field, String fieldName) {
        try {
            return LocalDate.parse(field.getText().trim(), DATE_FMT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " must be in dd/MM/yyyy format.");
        }
    }

    private long parsePhone(TextField field, String fieldName) {
        try {
            return Long.parseLong(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid number (digits only).");
        }
    }
}