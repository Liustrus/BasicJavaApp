package com.example.predictionapp.client.controller;

import com.example.predictionapp.client.ClientApp;
import com.example.predictionapp.client.HttpClientUtil;
import com.example.predictionapp.client.model.AuthSession;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    public void onLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            var body = new LoginRequest(username, password);
            JwtResponse response = HttpClientUtil.postJson(
                    "http://localhost:8080/api/auth/login",
                    body,
                    null,
                    JwtResponse.class
            );

            ClientApp.SESSION.setToken(response.getToken());
            ClientApp.SESSION.setUsername(username);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-view.fxml"));
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
        } catch (Exception e) {
            errorLabel.setText("Login failed: " + e.getMessage());
        }
    }

    public static class LoginRequest {
        public String username;
        public String password;
        public LoginRequest(String u, String p) { this.username = u; this.password = p; }
    }

    public static class JwtResponse {
        private String token;
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }
}
