package com.clinic;

import com.clinic.util.DataStore;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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
        try {
            DataStore.getInstance().loadAllData();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/clinic/view/role-selection-view.fxml"));
            Scene scene = new Scene(loader.load(), 1000, 700);

            String cssPath = getClass().getResource("/com/clinic/resources/styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);

            stage.setTitle("Clinic Management System");
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Startup Error");
            alert.setHeaderText("Application failed to start");
            alert.setContentText("An unexpected error occurred while loading the application.");
            alert.showAndWait();
        }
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