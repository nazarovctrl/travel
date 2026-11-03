package com.example.travelproject;

import com.example.travelproject.screens.MainScreen;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public class Main extends Application {
    public static Scene scene;
    public static void main(String[] args) {
        Application.launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        MainScreen firstScreen = new MainScreen(stage);

        // 2. Create the initial scene with that screen
        scene = new Scene(firstScreen);
        stage.setMinWidth(800);
        stage.setMinHeight(600);

        stage.setResizable(false);
        stage.setScene(scene);
        stage.setTitle("Travel Company");
        stage.show();
    }
}

