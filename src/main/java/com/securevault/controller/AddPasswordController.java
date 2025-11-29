package com.securevault.controller;

import com.securevault.database.PasswordEntryDAO;
import com.securevault.exception.CustomExceptions.DatabaseConnectionException;
import com.securevault.main.SessionManager;
import com.securevault.model.PasswordEntry;
import com.securevault.service.PasswordAnalyzer;
import com.securevault.service.PasswordGenerator;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;

public class AddPasswordController {

    @FXML private TextField siteField;
    @FXML private TextField usernameField;
    @FXML private TextField passwordField;
    @FXML private ProgressBar strengthBar;

    private PasswordEntryDAO passwordDAO = new PasswordEntryDAO();
    private PasswordGenerator generator = new PasswordGenerator();
    private PasswordAnalyzer analyzer = new PasswordAnalyzer();

    @FXML
    public void initialize() {
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> updateStrength(newVal));
    }

    private void updateStrength(String pwd) {
        int score = analyzer.calculateStrength(pwd);
        strengthBar.setProgress(score / 100.0);
        
        if (score < 25) strengthBar.setStyle("-fx-accent: red;");
        else if (score < 50) strengthBar.setStyle("-fx-accent: orange;");
        else if (score < 75) strengthBar.setStyle("-fx-accent: yellow;");
        else strengthBar.setStyle("-fx-accent: green;");
    }

    @FXML
    public void generateAndFill() {
        String pwd = generator.generate(16, true, true, true, true);
        passwordField.setText(pwd);
        
        ClipboardContent content = new ClipboardContent();
        content.putString(pwd);
        Clipboard.getSystemClipboard().setContent(content);
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText("✅ Mot de passe généré et copié !");
        alert.showAndWait();
    }

    @FXML
    public void save() {
        if (siteField.getText().isEmpty() || usernameField.getText().isEmpty() || passwordField.getText().isEmpty()) {
            showAlert("Erreur", "Tous les champs sont obligatoires");
            return;
        }

        try {
            int score = analyzer.calculateStrength(passwordField.getText());
            PasswordEntry entry = new PasswordEntry(
                SessionManager.getInstance().getCurrentUser().getUserId(),
                siteField.getText(),
                usernameField.getText(),
                passwordField.getText(),
                score
            );
            
            passwordDAO.insert(entry);
            close();
        } catch (DatabaseConnectionException e) {
            showAlert("Erreur", "Erreur base de données: " + e.getMessage());
        }
    }

    @FXML
    public void cancel() {
        close();
    }

    private void close() {
        Stage stage = (Stage) siteField.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
