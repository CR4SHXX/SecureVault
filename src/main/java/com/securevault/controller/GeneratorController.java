package com.securevault.controller;

import com.securevault.service.PasswordAnalyzer;
import com.securevault.service.PasswordGenerator;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;

public class GeneratorController {

    @FXML private TextField passwordField;
    @FXML private ProgressBar strengthBar;
    @FXML private Slider lengthSlider;
    @FXML private Label lengthLabel;
    @FXML private CheckBox upperCheck;
    @FXML private CheckBox lowerCheck;
    @FXML private CheckBox digitsCheck;
    @FXML private CheckBox symbolsCheck;

    private PasswordGenerator generator = new PasswordGenerator();
    private PasswordAnalyzer analyzer = new PasswordAnalyzer();

    @FXML
    public void initialize() {
        lengthSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            lengthLabel.setText("Longueur: " + newVal.intValue());
        });
        generate();
    }

    @FXML
    public void generate() {
        String pwd = generator.generate(
            (int) lengthSlider.getValue(),
            upperCheck.isSelected(),
            lowerCheck.isSelected(),
            digitsCheck.isSelected(),
            symbolsCheck.isSelected()
        );
        passwordField.setText(pwd);
        updateStrength(pwd);
    }

    private void updateStrength(String pwd) {
        int score = analyzer.calculateStrength(pwd);
        strengthBar.setProgress(score / 100.0);
        
        // Color logic could be added here via CSS classes
        if (score < 25) strengthBar.setStyle("-fx-accent: red;");
        else if (score < 50) strengthBar.setStyle("-fx-accent: orange;");
        else if (score < 75) strengthBar.setStyle("-fx-accent: yellow;");
        else strengthBar.setStyle("-fx-accent: green;");
    }

    @FXML
    public void copy() {
        ClipboardContent content = new ClipboardContent();
        content.putString(passwordField.getText());
        Clipboard.getSystemClipboard().setContent(content);
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText("✅ Copié !");
        alert.showAndWait();
    }

    @FXML
    public void close() {
        Stage stage = (Stage) passwordField.getScene().getWindow();
        stage.close();
    }
}
