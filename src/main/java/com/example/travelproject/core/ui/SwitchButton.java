package com.example.travelproject.core.ui;

import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class SwitchButton extends Pane {
    private final BooleanProperty switchedOn = new SimpleBooleanProperty(false);
    private final TranslateTransition transition = new TranslateTransition(Duration.millis(150));
    private final Rectangle background = new Rectangle(60, 35); // The "Pill"
    private final Circle thumb = new Circle(13);                // The "Circle"

    public SwitchButton() {
        this.setMaxSize(60, 35);
        // 1. Style the background
        background.setArcWidth(35);
        background.setArcHeight(35);
        background.setFill(Color.LIGHTGRAY);

        // 2. Style the thumb
        thumb.setCenterX(18);  // was 27
        thumb.setCenterY(17);

        thumb.setFill(Color.WHITE);

        // 3. Logic for moving the circle
        transition.setNode(thumb);

        getChildren().addAll(background, thumb);

        // 4. Click Listener
        setOnMouseClicked(event -> {
            switchedOn.set(!switchedOn.get());
        });

        // 5. State Listener (Animate the circle)
        switchedOn.addListener((obs, oldState, newState) -> {
            if (newState) {
                transition.setToX(22);   // was 25
                background.setFill(Color.web("#3B82F6"));
            } else {
                transition.setToX(0);    // was -9
                background.setFill(Color.LIGHTGRAY);
            }
            transition.play();
        });
    }

    public BooleanProperty switchedOnProperty() { return switchedOn; }
}