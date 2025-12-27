package com.socialmedia.controller;

import com.socialmedia.model.SocialNetwork;
import com.socialmedia.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AuthController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField regUsernameField;
    @FXML private TextField regEmailField;
    @FXML private PasswordField regPasswordField;

    private SocialNetwork socialNetwork;

    @FXML
    public void initialize() {
        socialNetwork = SocialNetwork.getInstance();
    }

    @FXML
    private void login() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Ошибка", "Заполните все поля");
            return;
        }

        User user = socialNetwork.login(email, password);
        if (user != null) {
            socialNetwork.setCurrentUserId(user.getId());
            openMainView();
        } else {
            showAlert("Ошибка", "Неверный email или пароль");
        }
    }

    @FXML
    private void register() {
        String username = regUsernameField.getText().trim();
        String email = regEmailField.getText().trim();
        String password = regPasswordField.getText().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert("Ошибка", "Заполните все поля");
            return;
        }

        if (password.length() < 4) {
            showAlert("Ошибка", "Пароль должен содержать минимум 4 символа");
            return;
        }


        boolean emailExists = socialNetwork.getUsers().values().stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));

        if (emailExists) {
            showAlert("Ошибка", "Пользователь с таким email уже существует");
            return;
        }

        User newUser = socialNetwork.registerUser(username, email, password);
        socialNetwork.setCurrentUserId(newUser.getId());
        openMainView();
    }

    @FXML
    private void showRegister() {
        try {
            Stage stage = (Stage) emailField.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/socialmedia/view/RegisterView.fxml"));
            stage.setScene(new Scene(root, 400, 400));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showLogin() {
        try {
            Stage stage = (Stage) regEmailField.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/socialmedia/view/LoginView.fxml"));
            stage.setScene(new Scene(root, 400, 400));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openMainView() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/socialmedia/view/MainView.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Social Media - Главная");
            stage.setScene(new Scene(root, 1200, 800));
            stage.show();


            Stage currentStage = (Stage) emailField.getScene().getWindow();
            currentStage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}