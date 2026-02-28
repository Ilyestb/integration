package controllers;

import entities.Utilisateur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import services.ServiceUtilisateur;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class SignupController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    // ✅ ADDED
    @FXML private ComboBox<Utilisateur.Role> roleCombo;

    @FXML private Button signupButton;
    @FXML private Hyperlink loginLink;

    private final ServiceUtilisateur serviceUtilisateur = new ServiceUtilisateur();

    @FXML
    public void initialize() {
        // ✅ Fill roles
        roleCombo.getItems().setAll(Utilisateur.Role.values());
        roleCombo.setValue(Utilisateur.Role.client); // default
    }

    @FXML
    private void handleSignup() {
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String email = emailField.getText().trim();
        String telephone = phoneField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        Utilisateur.Role role = roleCombo.getValue();

        if (!validateInputs(nom, prenom, email, telephone, password, confirmPassword, role)) {
            return;
        }

        try {
            if (serviceUtilisateur.emailExists(email)) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Cet email est déjà utilisé");
                return;
            }

            Utilisateur newUser = new Utilisateur(nom, prenom, email, password, telephone);
            newUser.setRole(role); // ✅ SAVE ROLE

            serviceUtilisateur.ajouter(newUser);

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Compte créé avec succès !");
            goToLogin();

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la création du compte: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean validateInputs(String nom, String prenom, String email, String telephone,
                                   String password, String confirmPassword, Utilisateur.Role role) {

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || telephone.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty() || role == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please fill in all fields (including role)");
            return false;
        }

        if (nom.length() < 2 || !nom.matches("[a-zA-Z\\s]+")) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please enter a valid last name (min 2 chars, letters only)");
            return false;
        }

        if (prenom.length() < 2 || !prenom.matches("[a-zA-Z\\s]+")) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please enter a valid first name (min 2 chars, letters only)");
            return false;
        }

        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        if (!Pattern.compile(emailRegex).matcher(email).matches()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please enter a valid email address");
            return false;
        }

        String phoneRegex = "^[+]?[0-9]{8,15}$";
        if (!telephone.matches(phoneRegex)) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please enter a valid phone number (8-15 digits, optional +)");
            return false;
        }

        if (password.length() < 6) {
            showAlert(Alert.AlertType.ERROR, "Error", "Password must be at least 6 characters long");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            showAlert(Alert.AlertType.ERROR, "Error", "Passwords do not match");
            return false;
        }

        return true;
    }

    @FXML
    private void goToLogin() {
        try {
            URL fxmlUrl = getClass().getResource("/Login.fxml");
            if (fxmlUrl == null) {
                showAlert(Alert.AlertType.ERROR, "Error", "Could not load login page");
                return;
            }

            Parent root = FXMLLoader.load(fxmlUrl);

            Stage stage = (Stage) loginLink.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login - TravelEase Agency");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not load login page: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}