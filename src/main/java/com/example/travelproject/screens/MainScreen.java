package com.example.travelproject.screens;

import com.example.travelproject.core.DataManager;
import com.example.travelproject.core.ui.CustomComponents;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;

public class MainScreen extends BorderPane {
    public MainScreen(Stage stage) {
        this.setStyle("-fx-background-color: white;"); // White background as in the image

        // 2. Create the Inner Grid for buttons
        GridPane grid = new GridPane();
        grid.setHgap(30);
        grid.setVgap(30); // Vertical spacing between buttons
        grid.setAlignment(Pos.CENTER); // Centered on the screen

        // 3. Create the Buttons with Style (Yellow, Rounded Corners)
        String buttonStyle =
                "-fx-background-color: #F8DA5B;" + // Yellow color from the image
                        "-fx-background-radius: 20;" +      // Large rounded corners
                        "-fx-font-family: 'Open Sans', 'Arial';" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 28;" +
                        "-fx-text-fill: black;" +           // Text color
                        "-fx-padding: 15 30 15 30;" +     // Inner padding for large button size
                        "-fx-cursor: hand;";            // Optional: Changes cursor on hover
        // "-fx-border-color: black; -fx-border-radius: 20; -fx-border-width: 1;"; // If you want a thin border as in the drawing

        Button operationsBtn = new Button("Operations");
        operationsBtn.setStyle(buttonStyle);

        Button hotelsBtn = new Button("Hotels");
        hotelsBtn.setStyle(buttonStyle);

        Button bookingBtn = new Button("Booking");
        bookingBtn.setStyle(buttonStyle);

        Button toursBtn = new Button("Tours");
        toursBtn.setStyle(buttonStyle);

        // Optional: Ensure all buttons have the exact same large width
        double prefWidth = 300;
        double prefHeight = 80;
        operationsBtn.setPrefSize(prefWidth, prefHeight);
        hotelsBtn.setPrefSize(prefWidth, prefHeight);
        bookingBtn.setPrefSize(prefWidth, prefHeight);
        toursBtn.setPrefSize(prefWidth, prefHeight);

        hotelsBtn.setGraphic(createIcon("hotel.png"));
        hotelsBtn.setContentDisplay(ContentDisplay.LEFT);
        hotelsBtn.setGraphicTextGap(15);

        operationsBtn.setGraphic(createIcon("appointment.png"));
        operationsBtn.setContentDisplay(ContentDisplay.LEFT);
        operationsBtn.setGraphicTextGap(15);

        bookingBtn.setGraphic(createIcon("pie-chart.png"));
        bookingBtn.setContentDisplay(ContentDisplay.LEFT);
        bookingBtn.setGraphicTextGap(15);

        toursBtn.setGraphic(createIcon("plane.png"));
        toursBtn.setContentDisplay(ContentDisplay.LEFT);
        toursBtn.setGraphicTextGap(15);

        hotelsBtn.setOnAction(e -> {
            ServicesScreen servicesScreen = new ServicesScreen(stage, "hotel");
            stage.getScene().setRoot(servicesScreen);
        });

        toursBtn.setOnAction(e -> {
            ServicesScreen servicesScreen = new ServicesScreen(stage, "tour");
            stage.getScene().setRoot(servicesScreen);
        });

        bookingBtn.setOnAction(e -> {
            Button hotelBtn = CustomComponents.generateButton("Hotel");
            Button tourBtn  = CustomComponents.generateButton("Tour");
            Stage popup = CustomComponents.generatePopUp("What to book?", hotelBtn, tourBtn);
            hotelBtn.setOnAction(ev -> {
                popup.close();
                stage.getScene().setRoot(new NewBookingScreen(stage, "hotel"));
            });
            tourBtn.setOnAction(ev -> {
                popup.close();
                stage.getScene().setRoot(new NewBookingScreen(stage, "tour"));
            });
            popup.show();
        });

        operationsBtn.setOnAction(ev -> {
            try {
                stage.getScene().setRoot(new ReportsScreen(stage));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        // 4. Add Buttons to the Grid (Column, Row)
        grid.add(operationsBtn, 0, 0); // Top Left
        grid.add(hotelsBtn, 1, 0);      // Top Right
        grid.add(bookingBtn, 0, 1);    // Bottom Left
        grid.add(toursBtn, 1, 1);      // Bottom Right

        // 5. Add the Grid to the BorderPane
        this.setCenter(grid);

        javafx.scene.layout.StackPane layeredLayout = new javafx.scene.layout.StackPane();
        layeredLayout.getChildren().add(grid);

        this.setCenter(layeredLayout); // Now center the layered layout

        // undo the last booking or new service (ChangeHistory stack)
        Button undoBtn = CustomComponents.generateButton("Undo last change");
        undoBtn.setDisable(!DataManager.getChanges().canUndo());
        if (DataManager.getChanges().canUndo()) {
            undoBtn.setText("Undo: " + DataManager.getChanges().lastChange().getDescription());
        }
        undoBtn.setOnAction(e -> {
            Button yesBtn = CustomComponents.generateButton("Undo");
            Button noBtn = CustomComponents.generateButton("Cancel");
            Stage popup = CustomComponents.generatePopUp(
                    "Undo " + DataManager.getChanges().lastChange().getDescription() + "?", yesBtn, noBtn);
            noBtn.setOnAction(ev -> popup.close());
            yesBtn.setOnAction(ev -> {
                popup.close();
                try {
                    DataManager.undoLastChange();
                } catch (IOException ex) {
                    CustomComponents.showError("Could not undo: " + ex.getMessage()).show();
                }
                stage.getScene().setRoot(new MainScreen(stage));
            });
            popup.show();
        });
        HBox bottom = new HBox(undoBtn);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new javafx.geometry.Insets(0, 0, 30, 0));
        this.setBottom(bottom);
    }

    // Helper method - add this inside your MainScreen class
    private ImageView createIcon(String imageName) {
        ImageView icon = new ImageView(new Image(
                getClass().getResourceAsStream("/com.example.travelproject.images/" + imageName)
        ));
        icon.setFitWidth(24);
        icon.setFitHeight(24);
        icon.setPreserveRatio(true);
        return icon;
    }


    // ── UI helper factories ───────────────────────────────────────────────────
}
