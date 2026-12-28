package com.example.travelproject.screens;

import com.example.travelproject.core.model.Booking;
import com.example.travelproject.core.ui.CustomComponents;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class PaymentConfirmScreen extends BorderPane {

    public PaymentConfirmScreen(Stage stage, Booking booking) {
        this.setPrefSize(800, 600);
        this.setStyle("-fx-background-color: white;");

        // ── Create and save Booking ───────────────────────────────────────────

        final Booking fBooking = booking;

        if (fBooking == null) {
            CustomComponents.showError("ERROR: Booking is null");
        }
        else {
            int pax = fBooking.getClientsList().size();
            String paxText = pax == 1 ? "1 person" : pax + " people";
            StackPane header = new StackPane();
            header.setPadding(new Insets(20, 50, 10, 50));

            Label title = CustomComponents.generateLabel(fBooking.getService().serviceType() + " \"" +
                    fBooking.getService().getName() + "\" is booked for " + paxText + "!");
            title.setWrapText(true);
            title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: black;");

            Button backBtn = CustomComponents.generateButton("← Home");
            backBtn.setOnAction(e -> stage.getScene().setRoot(new MainScreen(stage)));

            StackPane.setAlignment(title, Pos.CENTER);
            StackPane.setAlignment(backBtn, Pos.CENTER_LEFT);
            header.getChildren().addAll(backBtn, title);
            this.setTop(header);

            // ── Green tick ────────────────────────────────────────────────────────
            StackPane tick = buildTick();

            VBox center = new VBox(30, title, tick);
            center.setAlignment(Pos.CENTER);
            center.setPadding(new Insets(60, 80, 60, 80));
            this.setCenter(center);
        }
    }


    /** Green circle with a white tick mark. */
    private StackPane buildTick() {
        Circle circle = new Circle(55, Color.web("#22C55E"));

        Text tick = new Text("✓");
        tick.setStyle("-fx-font-size: 58px; -fx-font-weight: bold;");
        tick.setFill(Color.WHITE);

        StackPane pane = new StackPane(circle, tick);
        pane.setAlignment(Pos.CENTER);
        return pane;
    }
}