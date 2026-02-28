package controllers;

import entities.MessagePrive;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import services.ServiceMessagePrive;

import java.io.IOException;

public class SendMessageController {

    @FXML
    private TextField senderEmail;

    @FXML
    private TextField receiverEmail;

    @FXML
    private TextField subject;

    @FXML
    private TextArea messageContent;

    private ServiceMessagePrive service;

    @FXML
    public void initialize() {
        service = new ServiceMessagePrive();
    }

    // ✅ Méthode pour pré-remplir l'email de l'expéditeur
    public void setCurrentUserEmail(String email) {
        if (senderEmail != null) {
            senderEmail.setText(email);
        }
    }

    // ✅ Méthode pour pré-remplir l'email du destinataire
    public void setRecipientEmail(String email) {
        if (receiverEmail != null) {
            receiverEmail.setText(email);
        }
    }

    // ✅ Méthode avec 1 paramètre (int)
    public void setRecipientId(int id) {
        System.out.println("Recipient ID set to: " + id);
    }

    // ✅ Méthode avec 1 paramètre (String)
    public void setRecipientId(String id) {
        System.out.println("Recipient ID set to: " + id);
    }

    // ✅ NOUVELLE MÉTHODE : Accepte DEUX paramètres (int + String)
    public void setRecipientId(int id, String email) {
        System.out.println("Recipient ID: " + id + ", Email: " + email);
        if (receiverEmail != null) {
            receiverEmail.setText(email);
        }
    }

    @FXML
    private void sendMessage() {
        if (validateFields()) {
            try {
                String sender = senderEmail.getText().trim();
                String receiver = receiverEmail.getText().trim();
                String contenu = messageContent.getText().trim();

                if (subject != null && !subject.getText().trim().isEmpty()) {
                    contenu = "Sujet: " + subject.getText().trim() + "\n\n" + contenu;
                }

                MessagePrive message = new MessagePrive(
                        sender,
                        receiver,
                        contenu
                );

                service.ajouterMessage(message);
                showAlert("Succès", "Message envoyé avec succès!", Alert.AlertType.INFORMATION);
                clearFields();
            } catch (Exception e) {
                showAlert("Erreur", "Échec de l'envoi: " + e.getMessage(), Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void showForum(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Forum.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de revenir au forum", Alert.AlertType.ERROR);
        }
    }

    private boolean validateFields() {
        String sender = senderEmail.getText().trim();
        String receiver = receiverEmail.getText().trim();
        String contenu = messageContent.getText().trim();

        if (sender.isEmpty()) {
            showError("Veuillez entrer VOTRE email (expéditeur)");
            senderEmail.requestFocus();
            return false;
        }

        if (!isValidEmail(sender)) {
            showError("Veuillez entrer un email d'expéditeur valide");
            senderEmail.requestFocus();
            return false;
        }

        if (receiver.isEmpty()) {
            showError("Veuillez entrer l'email du DESTINATAIRE");
            receiverEmail.requestFocus();
            return false;
        }

        if (!isValidEmail(receiver)) {
            showError("Veuillez entrer un email de destinataire valide");
            receiverEmail.requestFocus();
            return false;
        }

        if (sender.equalsIgnoreCase(receiver)) {
            showError("Vous ne pouvez pas vous envoyer un message à vous-même");
            receiverEmail.requestFocus();
            return false;
        }

        if (contenu.isEmpty()) {
            showError("Veuillez entrer un message");
            messageContent.requestFocus();
            return false;
        }

        return true;
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email != null && email.matches(emailRegex);
    }

    private void clearFields() {
        if (senderEmail != null) senderEmail.clear();
        if (receiverEmail != null) receiverEmail.clear();
        if (subject != null) subject.clear();
        if (messageContent != null) messageContent.clear();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        showAlert("Erreur", message, Alert.AlertType.ERROR);
    }
}