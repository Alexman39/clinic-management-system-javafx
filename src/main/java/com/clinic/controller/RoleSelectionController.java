package com.clinic.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Controller for the role selection screen.
 */
public class RoleSelectionController {

    /**
     * Opens the staff dashboard.
     */
    @FXML
    private void handleStaffLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/clinic/view/dashboard-view.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 750);

            scene.getStylesheets().add(
                    getClass().getResource("/com/clinic/resources/styles.css").toExternalForm()
            );

            Stage stage = (Stage) javafx.stage.Window.getWindows()
                    .stream()
                    .filter(javafx.stage.Window::isShowing)
                    .findFirst()
                    .orElse(null);

            if (stage != null) {
                stage.setTitle("Clinic Management System - Staff Dashboard");
                stage.setScene(scene);
            }

        } catch (Exception e) {
            showError("Unable to open staff dashboard.");
            e.printStackTrace();
        }
    }

    /**
     * Shows a placeholder message for the doctor view.
     */
    @FXML
    private void handleDoctorLogin() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Doctor View");
        alert.setHeaderText("Phase 2");
        alert.setContentText("Doctor personal schedule view will be implemented later.");
        alert.showAndWait();
    }

    /**
     * Closes the current window.
     */
    private void closeCurrentWindow() {
        Stage stage = (Stage) javafx.stage.Window.getWindows()
                .stream()
                .filter(javafx.stage.Window::isShowing)
                .findFirst()
                .orElse(null);

        if (stage != null) {
            stage.close();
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