package com.securevault.controller;

import com.securevault.database.PasswordEntryDAO;
import com.securevault.exception.CustomExceptions.DatabaseConnectionException;
import com.securevault.main.Main;
import com.securevault.main.SessionManager;
import com.securevault.model.PasswordEntry;
import com.securevault.service.AnalysisService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardController {

    @FXML private Label totalCountLabel;
    @FXML private Label weakCountLabel;
    @FXML private Label strongCountLabel;
    @FXML private PieChart strengthPieChart;
    @FXML private VBox threadStatusBox;
    @FXML private ProgressBar globalProgress;
    @FXML private ListView<String> weakPasswordsList;
    @FXML private Button analyzeButton;

    private PasswordEntryDAO passwordDAO = new PasswordEntryDAO();
    private AnalysisService analysisService = new AnalysisService();
    private List<PasswordEntry> allPasswords;

    @FXML
    public void initialize() {
        loadData();
    }

    private void loadData() {
        try {
            allPasswords = passwordDAO.getAllByUser(SessionManager.getInstance().getCurrentUser().getUserId());
            updateStats(allPasswords);
        } catch (DatabaseConnectionException e) {
            e.printStackTrace();
        }
    }

    private void updateStats(List<PasswordEntry> passwords) {
        totalCountLabel.setText(String.valueOf(passwords.size()));
        
        long weak = passwords.stream().filter(p -> p.getStrengthScore() < 50).count();
        weakCountLabel.setText(String.valueOf(weak));
        
        long strong = passwords.stream().filter(p -> p.getStrengthScore() >= 75).count();
        strongCountLabel.setText(String.valueOf(strong));
        
        // Pie Chart
        Map<String, Long> byStrength = passwords.stream()
            .collect(Collectors.groupingBy(
                p -> {
                    int score = p.getStrengthScore();
                    if (score < 26) return "Très faible";
                    if (score < 51) return "Faible";
                    if (score < 76) return "Moyen";
                    if (score < 91) return "Fort";
                    return "Très fort";
                },
                Collectors.counting()
            ));
            
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        byStrength.forEach((k, v) -> pieData.add(new PieChart.Data(k, v)));
        strengthPieChart.setData(pieData);
        
        // Weak passwords list
        List<String> weakList = passwords.stream()
            .filter(p -> p.getStrengthScore() < 60)
            .map(p -> p.getSiteName() + " (" + p.getStrengthScore() + "%)")
            .collect(Collectors.toList());
        weakPasswordsList.setItems(FXCollections.observableArrayList(weakList));
    }

    @FXML
    public void startAnalysis() {
        analyzeButton.setDisable(true);
        threadStatusBox.getChildren().clear();
        globalProgress.setProgress(0);
        
        int threadCount = (int) Math.ceil(allPasswords.size() / 3.0);
        Label[] threadLabels = new Label[threadCount + 1]; // 1-based index
        
        for (int i = 1; i <= threadCount; i++) {
            Label lbl = new Label("Thread " + i + ": En attente...");
            threadLabels[i] = lbl;
            threadStatusBox.getChildren().add(lbl);
        }
        
        analysisService.analyzeAllPasswords(allPasswords, new AnalysisService.AnalysisCallback() {
            @Override
            public void onProgress(AnalysisService.AnalysisResult result, int threadId, String status) {
                Platform.runLater(() -> {
                    if (threadId < threadLabels.length) {
                        threadLabels[threadId].setText("Thread " + threadId + ": " + status);
                    }
                    globalProgress.setProgress((double) result.completedCount / allPasswords.size());
                });
            }

            @Override
            public void onComplete(AnalysisService.AnalysisResult result) {
                Platform.runLater(() -> {
                    analyzeButton.setDisable(false);
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Analyse terminée");
                    alert.setHeaderText(null);
                    alert.setContentText("Analyse terminée !\nFaibles: " + result.weakCount + 
                                       "\nMoyens: " + result.mediumCount + 
                                       "\nForts: " + result.strongCount);
                    alert.showAndWait();
                });
            }
        });
    }

    @FXML
    public void handleBack() {
        Main.setRoot("home");
    }
    
    @FXML
    public void handleLogout() {
        SessionManager.getInstance().logout();
        Main.setRoot("login");
    }
}
