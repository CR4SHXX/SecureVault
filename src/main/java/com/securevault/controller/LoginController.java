package com.securevault.controller;

import com.securevault.database.UserDAO;
import com.securevault.exception.CustomExceptions.*;
import com.securevault.main.Main;
import com.securevault.main.SessionManager;
import com.securevault.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoginController {

    @FXML private TextField loginUsername;
    @FXML private PasswordField loginPassword;
    @FXML private Label loginError;
    
    @FXML private TextField regUsername;
    @FXML private PasswordField regPassword;
    @FXML private Label regError;
    
    @FXML private VBox loginView;
    @FXML private VBox registerView;
    
    private UserDAO userDAO = new UserDAO();

    @FXML
    public void handleLogin() {
        try {
            User user = userDAO.login(loginUsername.getText(), loginPassword.getText());
            SessionManager.getInstance().login(user);
            Main.setRoot("home");
        } catch (UserNotFoundException | InvalidPasswordException e) {
            loginError.setText("❌ " + e.getMessage());
        } catch (DatabaseConnectionException e) {
            loginError.setText("❌ Erreur base de données");
            e.printStackTrace();
        }
    }

    @FXML
    public void handleRegister() {
        if (regUsername.getText().isEmpty() || regPassword.getText().isEmpty()) {
            regError.setText("❌ Champs obligatoires");
            return;
        }
        
        try {
            User newUser = new User(regUsername.getText(), regPassword.getText());
            userDAO.register(newUser);
            SessionManager.getInstance().login(newUser);
            Main.setRoot("home");
        } catch (DuplicateUsernameException e) {
            regError.setText("❌ Ce nom d'utilisateur existe déjà");
        } catch (DatabaseConnectionException e) {
            regError.setText("❌ Erreur base de données");
            e.printStackTrace();
        }
    }

    @FXML
    public void showRegister() {
        loginView.setVisible(false);
        loginView.setManaged(false);
        registerView.setVisible(true);
        registerView.setManaged(true);
    }

    @FXML
    public void showLogin() {
        registerView.setVisible(false);
        registerView.setManaged(false);
        loginView.setVisible(true);
        loginView.setManaged(true);
    }
}
