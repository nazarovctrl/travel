package com.example.travelproject.screens;

import com.example.travelproject.core.report.FinanceReport;
import com.example.travelproject.core.report.ServiceReport;
import com.example.travelproject.core.ui.CustomComponents;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class ReportsScreen extends BorderPane {
    public ReportsScreen(Stage stage) throws IOException {
        this.setPrefSize(800, 600);
        this.setStyle("-fx-background-color: white;");

        // ── Header ────────────────────────────────────────────────────────────
        StackPane header = new StackPane();
        header.setPadding(new Insets(20, 50, 10, 50));

        Label title = CustomComponents.generateLabel("Reports");
        title.setWrapText(true);

        Button backBtn = CustomComponents.generateButton("← Home");
        backBtn.setOnAction(e -> stage.getScene().setRoot(new MainScreen(stage)));

        StackPane.setAlignment(title, Pos.CENTER);
        StackPane.setAlignment(backBtn, Pos.CENTER_LEFT);
        header.getChildren().addAll(backBtn, title);
        this.setTop(header);

        HBox reportsContainer = new HBox(15);
        reportsContainer.setPadding(new Insets(20, 30, 20, 50));
        reportsContainer.setAlignment(Pos.TOP_CENTER);
        reportsContainer.setStyle("-fx-background-color: white;");

        VBox financeBox = new VBox(10);
        financeBox.setPadding(new Insets(25, 25, 25, 25));
        financeBox.setStyle("-fx-background-color: white; -fx-border-color: #000; -fx-border-radius: 20; -fx-border-width: 2");
        Label financeBoxTitle = CustomComponents.sectionDivider("P&L / Income statement");
        financeBoxTitle.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #1D4ED8;");
        financeBoxTitle.setPadding(new Insets(4, 0, 4, 0));
        Label financeText = CustomComponents.fieldLabel((new FinanceReport()).toString());
        Button downloadPDFBtn = CustomComponents.generateButton("Export as .PDF");
        Button downloadXLStn = CustomComponents.generateButton("Export as .XLS");
        HBox buttons = new HBox(downloadPDFBtn, downloadXLStn);
        buttons.setSpacing(10);
        downloadPDFBtn.setOnAction(e -> {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Select Report Save Location");

            directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));

            File selectedDirectory = directoryChooser.showDialog(stage);

            if (selectedDirectory != null) {
                String absolutePath = selectedDirectory.getAbsolutePath();

                try {
                    FinanceReport financeReport = new FinanceReport();
                    financeReport.generateFinanceReportPDF(absolutePath);
                } catch (IOException ex) {
                    CustomComponents.showError(ex.getMessage()).show();
                }

            } else {
                CustomComponents.showError("No folder chosen. Please try again!").show();
            }
        });
        downloadXLStn.setOnAction(e -> {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Select Report Save Location");

            directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));

            File selectedDirectory = directoryChooser.showDialog(stage);

            if (selectedDirectory != null) {
                String absolutePath = selectedDirectory.getAbsolutePath();

                try {
                    FinanceReport financeReport = new FinanceReport();
                    financeReport.generateFinanceReportXLS(absolutePath);
                } catch (IOException ex) {
                    CustomComponents.showError(ex.getMessage()).show();
                }

            } else {
                CustomComponents.showError("No folder chosen. Please try again!").show();
            }
        });
        financeBox.getChildren().addAll(financeBoxTitle, financeText, buttons);
        financeBox.setMaxHeight(Region.USE_PREF_SIZE);


        VBox serviceBox = new VBox(10);
        serviceBox.setPadding(new Insets(25, 25, 25, 25));
        serviceBox.setStyle("-fx-background-color: white; -fx-border-color: #000; -fx-border-radius: 20; -fx-border-width: 2");
        Label serviceTitle = CustomComponents.sectionDivider("Customer Service Report");
        serviceTitle.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #1D4ED8;");
        serviceTitle.setPadding(new Insets(4, 0, 4, 0));
        Label serviceText = CustomComponents.fieldLabel((new ServiceReport()).toString());
        Button downloadPDFBtn2 = CustomComponents.generateButton("Export as .PDF");
        Button downloadXLStn2 = CustomComponents.generateButton("Export as .XLS");
        HBox buttons2 = new HBox(downloadPDFBtn2, downloadXLStn2);
        buttons2.setSpacing(10);
        downloadPDFBtn2.setOnAction(e -> {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Select Report Save Location");

            directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));

            File selectedDirectory = directoryChooser.showDialog(stage);

            if (selectedDirectory != null) {
                String absolutePath = selectedDirectory.getAbsolutePath();

                try {
                    ServiceReport serviceReport = new ServiceReport();
                    serviceReport.generateServiceReportPDF(absolutePath);
                } catch (IOException ex) {
                    CustomComponents.showError(ex.getMessage()).show();
                }

            } else {
                CustomComponents.showError("No folder chosen. Please try again!").show();
            }
        });
        downloadXLStn2.setOnAction(e -> {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Select Report Save Location");

            directoryChooser.setInitialDirectory(new File(System.getProperty("user.home")));

            File selectedDirectory = directoryChooser.showDialog(stage);

            if (selectedDirectory != null) {
                String absolutePath = selectedDirectory.getAbsolutePath();

                try {
                    ServiceReport serviceReport = new ServiceReport();
                    serviceReport.generateServiceReportXLS(absolutePath);
                } catch (IOException ex) {
                    CustomComponents.showError(ex.getMessage()).show();
                }

            } else {
                CustomComponents.showError("No folder chosen. Please try again!").show();
            }
        });
        serviceBox.getChildren().addAll(serviceTitle, serviceText, buttons2);
        serviceBox.setMaxHeight(Region.USE_PREF_SIZE);

        reportsContainer.getChildren().addAll(financeBox, serviceBox);
        this.setCenter(reportsContainer);
    }
}
