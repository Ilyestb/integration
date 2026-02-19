package controllers;

import entities.Event;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import services.ServiceEvent;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class GestionEventController implements Initializable {

    // ── Champs formulaire ─────────────────────────────────────
    @FXML private TextField        titreField;
    @FXML private TextArea         descriptionField;
    @FXML private TextField        lieuField;
    @FXML private DatePicker       dateEventField;
    @FXML private DatePicker       dateFinField;
    @FXML private TextField        capaciteField;
    @FXML private TextField        prixField;
    @FXML private ComboBox<String> statutField;
    @FXML private TextField        imageField;

    // ── Mode update ───────────────────────────────────────────
    @FXML private Label idLabel;
    @FXML private Label statutBadge;

    // ── Feedback ──────────────────────────────────────────────
    @FXML private Label errorLabel;

    // ── Service ───────────────────────────────────────────────
    private final ServiceEvent serviceEvent = new ServiceEvent();
    private Event eventEnCours = null;

    // ─────────────────────────────────────────────────────────
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        statutField.setItems(FXCollections.observableArrayList(
                "active", "inactive", "expire", "complet"
        ));
        hideError();
    }

    // ── initData pour le mode modification ────────────────────
    public void initData(Event e) {
        this.eventEnCours = e;

        titreField.setText(e.getTitre());
        descriptionField.setText(e.getDescription());
        lieuField.setText(e.getLieu());
        prixField.setText(String.valueOf(e.getPrix()));
        capaciteField.setText(String.valueOf(e.getCapacite()));
        statutField.setValue(e.getStatut());
        imageField.setText(e.getImage() != null ? e.getImage() : "");

        if (e.getDateEvent() != null)
            dateEventField.setValue(e.getDateEvent().toLocalDate());
        if (e.getDateFin() != null)
            dateFinField.setValue(e.getDateFin().toLocalDate());

        if (idLabel    != null) idLabel.setText("#" + e.getIdEvent());
        if (statutBadge != null) {
            statutBadge.setText(e.getStatut());
            applyBadgeStyle(statutBadge, e.getStatut());
        }
    }

    // ── Ajouter ───────────────────────────────────────────────
    @FXML
    private void handleSave(ActionEvent event) {
        if (!validateForm()) return;
        try {
            serviceEvent.ajouter(buildFromForm());
            showSuccess("Événement ajouté avec succès !");
            clearForm();
            navigateTo("/event/listevent.fxml", event);
        } catch (SQLException e) {
            showError("Erreur base de données : " + e.getMessage());
        } catch (IOException e) {
            showError("Erreur navigation : " + e.getMessage());
        }
    }

    // ── Modifier ──────────────────────────────────────────────
    @FXML
    private void handleUpdate(ActionEvent event) {
        if (!validateForm()) return;
        if (eventEnCours == null) { showError("Aucun événement sélectionné."); return; }
        try {
            Event e = buildFromForm();
            e.setIdEvent(eventEnCours.getIdEvent());
            serviceEvent.modifier(e);
            showSuccess("Événement modifié avec succès !");
            navigateTo("/event/listevent.fxml", event);
        } catch (SQLException e) {
            showError("Erreur base de données : " + e.getMessage());
        } catch (IOException e) {
            showError("Erreur navigation : " + e.getMessage());
        }
    }

    // ── Supprimer ─────────────────────────────────────────────
    @FXML
    private void handleDelete(ActionEvent event) {
        if (eventEnCours == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer la suppression");
        confirm.setHeaderText("Supprimer « " + eventEnCours.getTitre() + " » ?");
        confirm.setContentText("Cette action est irréversible.");

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    serviceEvent.supprimer(eventEnCours.getIdEvent());
                    navigateTo("/event/listevent.fxml", event);
                } catch (SQLException e) {
                    showError("Erreur suppression : " + e.getMessage());
                } catch (IOException e) {
                    showError("Erreur navigation : " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleBrowseImage(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une image");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")
        );
        File file = fc.showOpenDialog(getStage(event));
        if (file != null) imageField.setText(file.getAbsolutePath());
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try { navigateTo("/event/listevent.fxml", event); }
        catch (IOException e) { showError("Erreur navigation : " + e.getMessage()); }
    }

    // ── Helpers ───────────────────────────────────────────────
    private Event buildFromForm() {
        Event e = new Event();
        e.setTitre(titreField.getText().trim());
        e.setDescription(descriptionField.getText().trim());
        e.setLieu(lieuField.getText().trim());
        e.setPrix(Double.parseDouble(prixField.getText().trim()));
        e.setCapacite(Integer.parseInt(capaciteField.getText().trim()));
        e.setStatut(statutField.getValue());
        e.setImage(imageField.getText().trim());
        e.setDateEvent(Date.valueOf(dateEventField.getValue()));
        e.setDateFin(Date.valueOf(dateFinField.getValue()));
        return e;
    }

    private boolean validateForm() {
        hideError();
        if (titreField.getText().isBlank())          { showError("Le titre est obligatoire.");         return false; }
        if (lieuField.getText().isBlank())           { showError("Le lieu est obligatoire.");          return false; }
        if (prixField.getText().isBlank())           { showError("Le prix est obligatoire.");          return false; }
        try {
            if (Double.parseDouble(prixField.getText().trim()) < 0)
            { showError("Le prix doit être positif."); return false; }
        } catch (NumberFormatException e) { showError("Prix invalide."); return false; }
        if (capaciteField.getText().isBlank())       { showError("La capacité est obligatoire.");      return false; }
        try {
            if (Integer.parseInt(capaciteField.getText().trim()) < 0)
            { showError("La capacité doit être ≥ 0."); return false; }
        } catch (NumberFormatException e) { showError("Capacité invalide."); return false; }
        if (statutField.getValue() == null)          { showError("Veuillez sélectionner un statut.");  return false; }
        if (dateEventField.getValue() == null)       { showError("La date de l'événement est obligatoire."); return false; }
        if (dateFinField.getValue() == null)         { showError("La date de fin est obligatoire.");   return false; }
        if (!dateFinField.getValue().isAfter(dateEventField.getValue()))
        { showError("La date de fin doit être après la date de l'événement."); return false; }
        return true;
    }

    private void clearForm() {
        titreField.clear(); descriptionField.clear(); lieuField.clear();
        prixField.clear();  capaciteField.clear();    imageField.clear();
        statutField.setValue(null);
        dateEventField.setValue(null); dateFinField.setValue(null);
    }

    private void showError(String msg) {
        if (errorLabel == null) return;
        errorLabel.setText("⚠  " + msg);
        errorLabel.setVisible(true); errorLabel.setManaged(true);
        errorLabel.getStyleClass().setAll("label-error");
    }
    private void showSuccess(String msg) {
        if (errorLabel == null) return;
        errorLabel.setText("✓  " + msg);
        errorLabel.setVisible(true); errorLabel.setManaged(true);
        errorLabel.getStyleClass().setAll("label-success");
    }
    private void hideError() {
        if (errorLabel == null) return;
        errorLabel.setVisible(false); errorLabel.setManaged(false);
    }

    private void applyBadgeStyle(Label badge, String statut) {
        badge.getStyleClass().clear();
        switch (statut) {
            case "active"  -> badge.getStyleClass().add("badge-active");
            case "expire"  -> badge.getStyleClass().add("badge-expired");
            case "complet" -> badge.getStyleClass().add("badge-full");
            default        -> badge.getStyleClass().add("badge-inactive");
        }
    }

    private void navigateTo(String path, ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
        Parent root = loader.load();
        getStage(event).getScene().setRoot(root);
    }

    private Stage getStage(ActionEvent event) {
        return (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
    }
}
