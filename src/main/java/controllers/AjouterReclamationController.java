package controllers;

import entities.Reclamation;
import entities.Utilisateur;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import services.ServiceReclamation;

import controllers.SessionManager;   // ou controllers.SessionManager حسب وين موجود

import java.sql.SQLException;

public class AjouterReclamationController {

    @FXML private Label titleLabel;
    @FXML private TextField sujetField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TextArea descriptionArea;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Label messageLabel;

    private ServiceReclamation serviceReclamation;
    private Utilisateur currentUser;
    private Reclamation reclamationToEdit;
    private ReclamationController parentController;  // Pour le mode édition depuis la liste

    public AjouterReclamationController() {
        serviceReclamation = new ServiceReclamation();
    }

    @FXML
    private void initialize() {
        typeComboBox.setItems(FXCollections.observableArrayList(
                "voyage", "excursion", "reservation", "visa"
        ));

        // ✅ récupérer user connecté automatiquement
        currentUser = SessionManager.getCurrentUser();

        System.out.println("DEBUG currentUser = " + currentUser);
    }

    // Méthode pour recevoir l'utilisateur connecté
    public void setCurrentUser(Utilisateur user) {
        this.currentUser = user;
    }

    // Méthode pour recevoir la réclamation à modifier (mode édition)
    public void setReclamationToEdit(Reclamation reclamation) {
        this.reclamationToEdit = reclamation;
        if (reclamation != null) {
            // Remplir le formulaire avec les données existantes
            titleLabel.setText("Modifier la réclamation");
            saveButton.setText("Modifier");
            sujetField.setText(reclamation.getSujet());
            typeComboBox.setValue(reclamation.getType().name());
            descriptionArea.setText(reclamation.getDescription());
        }
    }

    // Méthode pour recevoir le contrôleur parent (pour rafraîchir après modification)
    public void setParentController(ReclamationController controller) {
        this.parentController = controller;
    }

    @FXML
    private void handleSave() {
        if (!validateInputs()) {
            return;
        }

        try {
            if (reclamationToEdit == null) {

                if (currentUser == null) {
                    showMessage("Erreur: utilisateur non connecté. Veuillez vous reconnecter.", "error");
                    return;
                }

                int userId = currentUser.getId();  // ✅ IMPORTANT

                Reclamation nouvelleReclamation = new Reclamation(
                        sujetField.getText().trim(),
                        descriptionArea.getText().trim(),
                        Reclamation.TypeReclamation.valueOf(typeComboBox.getValue()),
                        userId
                );

                serviceReclamation.ajouter(nouvelleReclamation);
                showMessage("Réclamation ajoutée avec succès!", "success");

            } else {
                // Mode MODIFICATION
                reclamationToEdit.setSujet(sujetField.getText().trim());
                reclamationToEdit.setType(Reclamation.TypeReclamation.valueOf(typeComboBox.getValue()));
                reclamationToEdit.setDescription(descriptionArea.getText().trim());

                serviceReclamation.modifier(reclamationToEdit);
                showMessage("Réclamation modifiée avec succès!", "success");
            }

            // Fermer la fenêtre après 1 seconde et rafraîchir la liste parente
            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                    javafx.application.Platform.runLater(() -> {
                        // Rafraîchir la liste dans le parent si disponible
                        if (parentController != null) {
                            parentController.refreshData();
                        }
                        ((Stage) saveButton.getScene().getWindow()).close();
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (SQLException e) {
            showMessage("Erreur: " + e.getMessage(), "error");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancel() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private boolean validateInputs() {
        if (sujetField.getText().trim().isEmpty()) {
            showMessage("Veuillez saisir un sujet", "error");
            return false;
        }
        if (typeComboBox.getValue() == null) {
            showMessage("Veuillez sélectionner un type", "error");
            return false;
        }
        if (descriptionArea.getText().trim().isEmpty()) {
            showMessage("Veuillez saisir une description", "error");
            return false;
        }
        return true;
    }

    private void showMessage(String message, String type) {
        messageLabel.setText(message);
        messageLabel.getStyleClass().removeAll("success", "error");
        messageLabel.getStyleClass().add(type);
    }
}