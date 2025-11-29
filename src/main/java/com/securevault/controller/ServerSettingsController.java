package com.securevault.controller;

import com.securevault.database.PasswordEntryDAO;
import com.securevault.exception.CustomExceptions.DatabaseConnectionException;
import com.securevault.main.Main;
import com.securevault.main.SessionManager;
import com.securevault.model.PasswordEntry;
import com.securevault.service.SocketClient;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.io.IOException;
import java.util.List;

public class ServerSettingsController {

    @FXML private TextField hostField;
    @FXML private TextField portField;
    @FXML private Circle statusIndicator;
    @FXML private Label statusLabel;
    @FXML private ListView<String> backupList;
    @FXML private TextArea logArea;

    private SocketClient client = new SocketClient();
    private PasswordEntryDAO passwordDAO = new PasswordEntryDAO();

    @FXML
    public void initialize() {
        hostField.setText("localhost");
        portField.setText("8080");
        updateStatus(false);
    }

    @FXML
    public void connect() {
        try {
            String host = hostField.getText();
            int port = Integer.parseInt(portField.getText());
            
            client.connect(host, port);
            updateStatus(true);
            log("Connecté au serveur " + host + ":" + port);
            
            refreshBackups();
        } catch (Exception e) {
            log("Erreur de connexion: " + e.getMessage());
            updateStatus(false);
        }
    }

    @FXML
    public void disconnect() {
        client.disconnect();
        updateStatus(false);
        log("Déconnecté");
    }

    @FXML
    public void testConnection() {
        if (!client.isConnected()) {
            log("Non connecté !");
            return;
        }
        
        try {
            long time = client.ping();
            log("PING réussi: " + time + "ms");
        } catch (IOException e) {
            log("Erreur PING: " + e.getMessage());
        }
    }

    @FXML
    public void saveNow() {
        if (!client.isConnected()) {
            log("Non connecté !");
            return;
        }
        
        try {
            int userId = SessionManager.getInstance().getCurrentUser().getUserId();
            List<PasswordEntry> passwords = passwordDAO.getAllByUser(userId);
            
            String response = client.saveToServer(userId, passwords);
            log("Sauvegarde: " + response);
            refreshBackups();
        } catch (Exception e) {
            log("Erreur sauvegarde: " + e.getMessage());
        }
    }

    @FXML
    public void restore() {
        if (!client.isConnected()) {
            log("Non connecté !");
            return;
        }
        
        try {
            int userId = SessionManager.getInstance().getCurrentUser().getUserId();
            List<PasswordEntry> restored = client.restoreFromServer(userId);
            
            for (PasswordEntry entry : restored) {
                passwordDAO.insert(entry);
            }
            
            log("Restauré " + restored.size() + " mots de passe.");
        } catch (Exception e) {
            log("Erreur restauration: " + e.getMessage());
        }
    }

    private void refreshBackups() {
        if (!client.isConnected()) return;
        
        try {
            int userId = SessionManager.getInstance().getCurrentUser().getUserId();
            List<String> backups = client.listBackups(userId);
            backupList.setItems(FXCollections.observableArrayList(backups));
        } catch (IOException e) {
            log("Erreur liste backups: " + e.getMessage());
        }
    }

    private void updateStatus(boolean connected) {
        if (connected) {
            statusIndicator.setFill(Color.GREEN);
            statusLabel.setText("Connecté");
        } else {
            statusIndicator.setFill(Color.RED);
            statusLabel.setText("Déconnecté");
        }
    }

    private void log(String msg) {
        logArea.appendText(msg + "\n");
    }

    @FXML
    public void handleBack() {
        client.disconnect();
        Main.setRoot("home");
    }
    
    @FXML
    public void handleLogout() {
        client.disconnect();
        SessionManager.getInstance().logout();
        Main.setRoot("login");
    }
}
