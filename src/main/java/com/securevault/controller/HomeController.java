package com.securevault.controller;

import com.securevault.main.Main;
import com.securevault.main.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class HomeController {

    @FXML private Label welcomeLabel;

    @FXML
    public void initialize() {
        if (SessionManager.getInstance().isLoggedIn()) {
            welcomeLabel.setText("Connecté: " + SessionManager.getInstance().getCurrentUser().getUsername());
        }
    }

    @FXML
    public void handleLogout() {
        SessionManager.getInstance().logout();
        Main.setRoot("login");
    }

    @FXML
    public void openGenerator() {
        openPopup("generator_popup", "Générateur de Mot de Passe");
    }

    @FXML
    public void openAddPassword() {
        openPopup("add_password_popup", "Ajouter un Mot de Passe");
    }

    @FXML
    public void goToList() {
        Main.setRoot("password_list");
    }

    @FXML
    public void goToDashboard() {
        Main.setRoot("dashboard");
    }

    @FXML
    public void goToServerSettings() {
        Main.setRoot("server_settings");
    }

    private void openPopup(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/securevault/view/" + fxml + ".fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
