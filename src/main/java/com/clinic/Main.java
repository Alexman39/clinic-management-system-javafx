package com.clinic;

import com.clinic.util.DataStore;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Entry point for the Clinic Management System application.
 */
public class Main extends Application {

    /**
     * Starts the JavaFX application.
     *
     * @param stage the primary stage
     */
    @Override
    public void start(Stage stage) {
        DataStore.getInstance().loadAllData();

        Label label = new Label("Clinic Management System");
        StackPane root = new StackPane(label);

        Scene scene = new Scene(root, 900, 600);

        stage.setTitle("Clinic Management System");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Main method that launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}