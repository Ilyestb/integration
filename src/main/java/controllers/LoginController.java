package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import entities.Utilisateur;
import services.ServiceUtilisateur;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @FXML private Label messageLabel;
    @FXML private Hyperlink forgotPasswordLink;
    @FXML private Hyperlink signupLink;

    private ServiceUtilisateur serviceUtilisateur;

    @FXML
    private void initialize() {
        serviceUtilisateur = new ServiceUtilisateur();

        if (forgotPasswordLink != null) {
            forgotPasswordLink.setOnAction(event -> handleForgotPassword());
        }
        if (signupLink != null) {
            signupLink.setOnAction(event -> handleSignup());
        }

        System.out.println("✅ LoginController initialisé (sans choix de rôle)");
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs");
            return;
        }

        messageLabel.setText("Connexion en cours...");

        try {
            Utilisateur user = serviceUtilisateur.login(email, password);

            if (user != null) {
                messageLabel.setText("");
                SessionManager.setCurrentUser(user);

                String userRole = user.getRole().toString();

                String welcomeMessage = "Bienvenue " + user.getPrenom() + " " + user.getNom() + " !";
                if ("admin".equals(userRole)) welcomeMessage += " (Administrateur)";
                else if ("agent".equals(userRole)) welcomeMessage += " (Agent)";
                else welcomeMessage += " (Client)";

                showSuccess("Succès", welcomeMessage);

                // ✅ Redirection selon rôle (optionnel)
                loadDashboardByRole(userRole);

            } else {
                messageLabel.setText("Email ou mot de passe incorrect");
                showAlert("Erreur", "Email ou mot de passe incorrect");
            }

        } catch (SQLException e) {
            messageLabel.setText("Erreur de connexion à la base de données");
            e.printStackTrace();
            showAlert("Erreur", "Erreur de base de données: " + e.getMessage());
        }
    }

    @FXML
    private void handleSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Signup.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) signupLink.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("TravelEase - Inscription");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir la page d'inscription: " + e.getMessage());
        }
    }

    @FXML
    private void handleForgotPassword() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ForgotPassword.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) forgotPasswordLink.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("TravelEase - Récupération de mot de passe");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir la page de récupération");
        }
    }

    // ✅ Redirection selon le rôle stocké en base
    private void loadDashboardByRole(String role) {
        try {
            String fxml;

            if ("admin".equalsIgnoreCase(role)) {
                fxml = "/DashboardBack_Office.fxml";    // change si ton fichier a un autre nom
            } else if ("agent".equalsIgnoreCase(role)) {
                fxml = "/DashboardBack_Office.fxml";    // change si ton fichier a un autre nom
            } else {
                fxml = "/DashboardFront_Office.fxml";         // client dashboard chez toi
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();

            Stage stage = (Stage) emailField.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/Style.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("TravelEase - Tableau de bord");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger le tableau de bord (vérifie le nom du FXML)");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showSuccess(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}