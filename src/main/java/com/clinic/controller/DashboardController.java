package com.clinic.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Controller for the main dashboard screen.
 */
public class DashboardController {

    @FXML
    private StackPane contentArea;

    /**
     * Initializes the dashboard by loading the default view.
     */
    @FXML
    private void initialize() {
        loadView("/com/clinic/view/patients-view.fxml");
    }

    /**
     * Loads the patients screen into the content area.
     */
    @FXML
    private void showPatientsView() {
        loadView("/com/clinic/view/patients-view.fxml");
    }

    /**
     * Loads the doctors screen into the content area.
     */
    @FXML
    private void showDoctorsView() {
        loadView("/com/clinic/view/doctors-view.fxml");
    }

    /**
     * Loads the schedules screen into the content area.
     */
    @FXML
    private void showSchedulesView() {
        loadView("/com/clinic/view/schedule-view.fxml");
    }

    /**
     * Loads the appointments screen into the content area.
     */
    @FXML
    private void showAppointmentsView() {
        loadView("/com/clinic/view/appointments-view.fxml");
    }

    /**
     * Returns to the role selection screen.
     */
    @FXML
    private void handleSwitchRole() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/clinic/view/role-selection-view.fxml"));
            Parent root = loader.load();

            javafx.scene.Scene scene = new javafx.scene.Scene(root, 1000, 700);
            scene.getStylesheets().add(
                    getClass().getResource("/com/clinic/resources/styles.css").toExternalForm()
            );

            Stage currentStage = (Stage) contentArea.getScene().getWindow();
            currentStage.setTitle("Clinic Management System");
            currentStage.setScene(scene);

        } catch (Exception e) {
            showError("Unable to return to role selection.");
            e.printStackTrace();
        }
    }

    /**
     * Loads an FXML view into the center content area.
     *
     * @param fxmlPath the path to the FXML file
     */
    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (Exception e) {
            showError("Unable to load view: " + fxmlPath);
            e.printStackTrace();
        }
    }

    /**
     * Shows an error alert.
     *
     * @param message the message to display
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("Navigation Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}