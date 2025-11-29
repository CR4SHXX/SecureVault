package com.securevault.controller;

import com.securevault.database.PasswordEntryDAO;
import com.securevault.exception.CustomExceptions.CSVImportException;
import com.securevault.exception.CustomExceptions.DatabaseConnectionException;
import com.securevault.main.Main;
import com.securevault.main.SessionManager;
import com.securevault.model.PasswordEntry;
import com.securevault.service.CSVService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PasswordListController {

    @FXML private Label userLabel;
    @FXML private TextField searchField;
    @FXML private TableView<PasswordEntry> passwordTable;
    @FXML private TableColumn<PasswordEntry, String> siteColumn;
    @FXML private TableColumn<PasswordEntry, String> usernameColumn;
    @FXML private TableColumn<PasswordEntry, String> passwordColumn;
    @FXML private TableColumn<PasswordEntry, Number> strengthColumn;
    @FXML private TableColumn<PasswordEntry, Void> actionsColumn;
    @FXML private Label totalLabel;

    private PasswordEntryDAO passwordDAO = new PasswordEntryDAO();
    private CSVService csvService = new CSVService();
    private ObservableList<PasswordEntry> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        userLabel.setText(SessionManager.getInstance().getCurrentUser().getUsername());
        
        siteColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSiteName()));
        usernameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmailUsername()));
        passwordColumn.setCellValueFactory(cellData -> new SimpleStringProperty("••••••••••")); // Masked
        strengthColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getStrengthScore()));
        
        setupActionsColumn();
        loadData();
        
        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterList(newValue));
    }

    private void loadData() {
        try {
            List<PasswordEntry> list = passwordDAO.getAllByUser(SessionManager.getInstance().getCurrentUser().getUserId());
            masterData.setAll(list);
            passwordTable.setItems(masterData);
            updateTotal();
        } catch (DatabaseConnectionException e) {
            showAlert("Erreur", "Impossible de charger les mots de passe: " + e.getMessage());
        }
    }

    private void filterList(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            passwordTable.setItems(masterData);
        } else {
            List<PasswordEntry> filtered = masterData.stream()
                .filter(p -> p.getSiteName().toLowerCase().contains(searchText.toLowerCase()) ||
                             p.getEmailUsername().toLowerCase().contains(searchText.toLowerCase()))
                .collect(Collectors.toList());
            passwordTable.setItems(FXCollections.observableArrayList(filtered));
        }
        updateTotal();
    }

    private void updateTotal() {
        totalLabel.setText("Total: " + passwordTable.getItems().size() + " mots de passe");
    }

    private void setupActionsColumn() {
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button copyBtn = new Button("📋");
            private final Button editBtn = new Button("✏️");
            private final Button deleteBtn = new Button("🗑️");
            private final javafx.scene.layout.HBox pane = new javafx.scene.layout.HBox(5, copyBtn, editBtn, deleteBtn);

            {
                copyBtn.setOnAction(event -> {
                    PasswordEntry entry = getTableView().getItems().get(getIndex());
                    copyToClipboard(entry.getPassword());
                });
                
                editBtn.setOnAction(event -> {
                    PasswordEntry entry = getTableView().getItems().get(getIndex());
                    openEditPopup(entry);
                });
                
                deleteBtn.setOnAction(event -> {
                    PasswordEntry entry = getTableView().getItems().get(getIndex());
                    deleteEntry(entry);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });
    }

    private void copyToClipboard(String text) {
        ClipboardContent content = new ClipboardContent();
        content.putString(text);
        Clipboard.getSystemClipboard().setContent(content);
        showAlert("Succès", "Mot de passe copié !");
    }

    private void deleteEntry(PasswordEntry entry) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer ce mot de passe ?");
        alert.setContentText("Cette action est irréversible.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                passwordDAO.delete(entry.getEntryId());
                masterData.remove(entry);
                updateTotal();
            } catch (DatabaseConnectionException e) {
                showAlert("Erreur", "Erreur lors de la suppression: " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleAdd() {
        openPopup("add_password_popup", "Ajouter un Mot de Passe");
        loadData(); // Refresh after add
    }

    @FXML
    public void handleImport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importer CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv"));
        File file = fileChooser.showOpenDialog(passwordTable.getScene().getWindow());
        
        if (file != null) {
            try {
                List<PasswordEntry> imported = csvService.importFromCSV(file, SessionManager.getInstance().getCurrentUser().getUserId());
                for (PasswordEntry entry : imported) {
                    passwordDAO.insert(entry);
                }
                loadData();
                showAlert("Succès", "✅ " + imported.size() + " mots de passe importés");
            } catch (IOException | CSVImportException | DatabaseConnectionException e) {
                showAlert("Erreur", "Erreur d'importation: " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv"));
        File file = fileChooser.showSaveDialog(passwordTable.getScene().getWindow());
        
        if (file != null) {
            try {
                csvService.exportToCSV(masterData, file);
                showAlert("Succès", "✅ Export réussi");
            } catch (IOException e) {
                showAlert("Erreur", "Erreur d'exportation: " + e.getMessage());
            }
        }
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

    private void openEditPopup(PasswordEntry entry) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/securevault/view/edit_password_popup.fxml"));
            Parent root = loader.load();
            
            EditPasswordController controller = loader.getController();
            controller.setEntry(entry);
            
            Stage stage = new Stage();
            stage.setTitle("Modifier Mot de Passe");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
            
            loadData(); // Refresh after edit
        } catch (IOException e) {
            e.printStackTrace();
        }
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

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
