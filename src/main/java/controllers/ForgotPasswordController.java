package controllers;

import entities.Utilisateur;
import services.SMSService;
import services.ServiceReclamation;
import services.ServiceUtilisateur;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;

public class ForgotPasswordController {
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField resetCodeField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;
    @FXML private VBox requestSection;
    @FXML private VBox resetSection;
    @FXML private Button sendCodeButton;
    @FXML private Button verifyCodeButton;
    @FXML private Button resetPasswordButton;
    @FXML private Button backToLoginButton;

    private ServiceUtilisateur serviceUtilisateur;  // <-- AJOUTÉ (était manquant)
    private SMSService smsService;
    private ServiceReclamation serviceReclamation;
    private String currentResetToken;
    private String currentUserPhone;
    private String currentUserEmail;

    // Stockage temporaire des tokens
    private static Map<String, ResetTokenInfo> resetTokens = new HashMap<>();

    // Classe interne pour stocker les informations du token
    private static class ResetTokenInfo {
        String token;
        String email;
        String phone;
        long expiryTime;

        ResetTokenInfo(String token, String email, String phone) {
            this.token = token;
            this.email = email;
            this.phone = phone;
            this.expiryTime = System.currentTimeMillis() + (15 * 60 * 1000); // 15 minutes
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    public ForgotPasswordController() {
        this.serviceUtilisateur = new ServiceUtilisateur();  // <-- INITIALISATION
        this.smsService = new SMSService();
        this.serviceReclamation = new ServiceReclamation();
    }

    @FXML
    public void initialize() {
        // Initialiser les sections
        resetSection.setVisible(false);
        resetSection.setManaged(false);

        // Ajouter des écouteurs pour validation
        setupValidation();
    }

    private void setupValidation() {
        // Validation en temps réel
        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            validatePhoneField();
        });

        emailField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateEmailField();
        });
    }

    @FXML
    private void handleSendCode() {
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        // Validation
        if (email.isEmpty() && phone.isEmpty()) {
            showMessage("Veuillez entrer votre email ou numéro de téléphone", Alert.AlertType.ERROR);
            return;
        }

        try {
            // Chercher l'utilisateur par email ou téléphone
            Utilisateur user = findUserByEmailOrPhone(email, phone);

            if (user == null) {
                showMessage("Aucun utilisateur trouvé avec ces informations", Alert.AlertType.ERROR);
                return;
            }

            // Vérifier si le service SMS est configuré
            if (!smsService.isConfigured()) {
                showMessage("Service SMS non configuré. Veuillez contacter l'administrateur.",
                        Alert.AlertType.ERROR);
                return;
            }

            // Générer un token unique
            String resetToken = generateResetToken();

            // Sauvegarder le token avec les informations de l'utilisateur
            resetTokens.put(resetToken, new ResetTokenInfo(resetToken, user.getEmail(), user.getTelephone()));

            // Envoyer le SMS
            boolean smsSent = smsService.sendPasswordResetSMS(user.getTelephone(), resetToken);

            if (smsSent) {
                currentResetToken = resetToken;
                currentUserPhone = user.getTelephone();
                currentUserEmail = user.getEmail();

                // Basculer vers la section de réinitialisation
                requestSection.setVisible(false);
                requestSection.setManaged(false);
                resetSection.setVisible(true);
                resetSection.setManaged(true);

                showMessage("Code de réinitialisation envoyé par SMS au " + maskPhoneNumber(user.getTelephone()),
                        Alert.AlertType.INFORMATION);
            } else {
                showMessage("Échec de l'envoi du SMS. Veuillez réessayer.", Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            showMessage("Erreur: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleVerifyCode() {
        String enteredCode = resetCodeField.getText().trim();

        if (enteredCode.isEmpty()) {
            showMessage("Veuillez entrer le code de réinitialisation", Alert.AlertType.ERROR);
            return;
        }

        ResetTokenInfo tokenInfo = resetTokens.get(enteredCode);

        if (tokenInfo == null) {
            showMessage("Code invalide", Alert.AlertType.ERROR);
            return;
        }

        if (tokenInfo.isExpired()) {
            resetTokens.remove(enteredCode);
            showMessage("Code expiré. Veuillez demander un nouveau code.", Alert.AlertType.ERROR);
            return;
        }

        // Code valide
        currentResetToken = enteredCode;
        showMessage("Code vérifié avec succès. Vous pouvez maintenant réinitialiser votre mot de passe.",
                Alert.AlertType.INFORMATION);

        // Activer les champs de mot de passe
        newPasswordField.setDisable(false);
        confirmPasswordField.setDisable(false);
        resetPasswordButton.setDisable(false);
    }

    @FXML
    private void handleResetPassword() {
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validation
        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showMessage("Veuillez remplir tous les champs", Alert.AlertType.ERROR);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            showMessage("Les mots de passe ne correspondent pas", Alert.AlertType.ERROR);
            return;
        }

        if (newPassword.length() < 6) {
            showMessage("Le mot de passe doit contenir au moins 6 caractères", Alert.AlertType.ERROR);
            return;
        }

        ResetTokenInfo tokenInfo = resetTokens.get(currentResetToken);

        if (tokenInfo == null || tokenInfo.isExpired()) {
            showMessage("Session expirée. Veuillez recommencer.", Alert.AlertType.ERROR);
            handleBackToLogin();
            return;
        }

        try {
            // Mettre à jour le mot de passe
            boolean updated = updateUserPassword(tokenInfo.email, newPassword);

            if (updated) {
                // Nettoyer le token utilisé
                resetTokens.remove(currentResetToken);

                // Envoyer une confirmation par SMS
                smsService.sendCustomSMS(tokenInfo.phone,
                        "Votre mot de passe a été réinitialisé avec succès. Si vous n'êtes pas à l'origine de cette action, contactez le support.");

                showMessage("Mot de passe réinitialisé avec succès!", Alert.AlertType.INFORMATION);

                // Rediriger vers la page de connexion
                handleBackToLogin();
            } else {
                showMessage("Erreur lors de la réinitialisation", Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            showMessage("Erreur: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            // Charger la page de connexion
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) backToLoginButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion - TravelEase");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showMessage("Erreur lors du retour à la page de connexion", Alert.AlertType.ERROR);
        }
    }

    // MÉTHODE CORRIGÉE - Une seule définition
    private Utilisateur findUserByEmailOrPhone(String email, String phone) {
        try {
            if (email != null && !email.isEmpty()) {
                // Chercher par email
                return serviceUtilisateur.getByEmail(email);
            } else if (phone != null && !phone.isEmpty()) {
                // Chercher par téléphone
                return serviceUtilisateur.getByPhone(phone);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private boolean updateUserPassword(String email, String newPassword) throws SQLException {
        return serviceUtilisateur.updatePassword(email, newPassword);
    }

    private String generateResetToken() {
        return UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private String maskPhoneNumber(String phone) {
        if (phone == null || phone.length() < 4) return phone;
        return phone.substring(0, phone.length() - 4) + "****";
    }

    private void validatePhoneField() {
        String phone = phoneField.getText();
        if (!phone.isEmpty() && !phone.matches("^[0-9+\\s-]+$")) {
            phoneField.setStyle("-fx-border-color: red;");
        } else {
            phoneField.setStyle("");
        }
    }

    private void validateEmailField() {
        String email = emailField.getText();
        if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            emailField.setStyle("-fx-border-color: red;");
        } else {
            emailField.setStyle("");
        }
    }

    private void showMessage(String message, Alert.AlertType type) {
        messageLabel.setText(message);
        messageLabel.setStyle(type == Alert.AlertType.ERROR ? "-fx-text-fill: red;" : "-fx-text-fill: green;");

        // Afficher aussi une alerte pour les messages importants
        if (type == Alert.AlertType.ERROR || type == Alert.AlertType.INFORMATION) {
            Alert alert = new Alert(type);
            alert.setTitle(type == Alert.AlertType.ERROR ? "Erreur" : "Information");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }
    }
}