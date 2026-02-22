package controllers;

import entities.Offre;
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
import services.ServiceOffre;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ResourceBundle;

/**
 * Controller FXML pour addoffre.fxml ET updateoffre.fxml.
 *
 * Mode "ajout" : offreEnCours == null
 * Mode "update" : offreEnCours != null
 */
public class GestionOffreController implements Initializable {

    // ── Champs du formulaire ──────────────────────────────────
    @FXML private TextField titreField;
    @FXML private ComboBox<String> typeField;
    @FXML private TextArea descriptionField;
    @FXML private TextField prixField;
    @FXML private TextField placesField;
    @FXML private ComboBox<String> statutField;
    @FXML private DatePicker dateDebutField;
    @FXML private DatePicker dateFinField;
    @FXML private TextField imageField;

    // ── Mode update ──────────────────────────────────────────
    @FXML private TextField idField; // champ caché
    @FXML private Label idLabel;     // affichage "#12"
    @FXML private Label statutBadge;

    @FXML private Label errorLabel;

    private final ServiceOffre serviceOffre = new ServiceOffre();
    private Offre offreEnCours = null; // null = ajout, non null = modification

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Remplir ComboBox
        typeField.setItems(FXCollections.observableArrayList(
                "voyage", "excursion", "vol", "hebergement", "circuit", "croisiere"
        ));
        statutField.setItems(FXCollections.observableArrayList(
                "active", "inactive", "expire", "complet"
        ));
        hideError();
    }

    /** Pré-remplir le formulaire pour la modification */
    public void initData(Offre o) {
        this.offreEnCours = o;

        titreField.setText(o.getTitre());
        typeField.setValue(o.getTypeOffre());
        descriptionField.setText(o.getDescription());
        prixField.setText(String.valueOf(o.getPrix()));
        placesField.setText(String.valueOf(o.getPlacesDisponibles()));
        statutField.setValue(o.getStatut());
        imageField.setText(o.getImage() != null ? o.getImage() : "");

        if (o.getDateDebut() != null)
            dateDebutField.setValue(o.getDateDebut().toLocalDate());
        if (o.getDateFin() != null)
            dateFinField.setValue(o.getDateFin().toLocalDate());

        if (idLabel != null) idLabel.setText("#" + o.getIdOffre());
        if (idField != null) idField.setText(String.valueOf(o.getIdOffre()));
        if (statutBadge != null) {
            statutBadge.setText(o.getStatut());
            applyBadgeStyle(statutBadge, o.getStatut());
        }
    }

    // ── ACTIONS ──────────────────────────────────────────────

    /** Enregistrer l'offre (ajout) */
    @FXML
    private void handleSave(ActionEvent event) {
        if (!validateForm()) return;
        try {
            Offre o = buildOffreFromForm();
            serviceOffre.ajouter(o);
            showSuccess("Offre ajoutée avec succès !");
            clearForm();
            navigateTo("/offre/listoffre.fxml", event);
        } catch (SQLException e) {
            showError("Erreur base de données : " + e.getMessage());
        } catch (IOException e) {
            showError("Erreur de navigation : " + e.getMessage());
        }
    }

    /** Modifier l'offre existante */
    @FXML
    private void handleUpdate(ActionEvent event) {
        if (!validateForm()) return;
        if (offreEnCours == null) { showError("Aucune offre sélectionnée."); return; }

        try {
            Offre o = buildOffreFromForm();
            o = new Offre(
                    offreEnCours.getIdOffre(),
                    o.getTitre(), o.getDescription(), o.getTypeOffre(),
                    o.getPrix(), o.getDateDebut(), o.getDateFin(),
                    o.getStatut(), o.getPlacesDisponibles(), o.getImage()
            );
            serviceOffre.modifier(o);
            showSuccess("Offre modifiée avec succès !");
            navigateTo("/offre/listoffre.fxml", event);
        } catch (SQLException e) {
            showError("Erreur base de données : " + e.getMessage());
        } catch (IOException e) {
            showError("Erreur de navigation : " + e.getMessage());
        }
    }

    /** Supprimer l'offre */
    @FXML
    private void handleDelete(ActionEvent event) {
        if (offreEnCours == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer la suppression");
        confirm.setHeaderText("Supprimer l'offre « " + offreEnCours.getTitre() + " » ?");
        confirm.setContentText("Cette action est irréversible.");
        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    serviceOffre.supprimer(offreEnCours.getIdOffre());
                    navigateTo("/offre/listoffre.fxml", event);
                } catch (SQLException e) {
                    showError("Erreur suppression : " + e.getMessage());
                } catch (IOException e) {
                    showError("Erreur navigation : " + e.getMessage());
                }
            }
        });
    }

    /** Choisir une image */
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

    /** Retour / annuler */
    @FXML
    private void handleBack(ActionEvent event) {
        try { navigateTo("/offre/listoffre.fxml", event); }
        catch (IOException e) { showError("Erreur navigation : " + e.getMessage()); }
    }

    // ── HELPERS ──────────────────────────────────────────────

    private Offre buildOffreFromForm() {
        String titre       = titreField.getText().trim();
        String description = descriptionField.getText().trim();
        String type        = typeField.getValue();
        double prix        = Double.parseDouble(prixField.getText().trim());
        int places         = Integer.parseInt(placesField.getText().trim());
        String statut      = statutField.getValue();
        Date dateDebut     = Date.valueOf(dateDebutField.getValue());
        Date dateFin       = Date.valueOf(dateFinField.getValue());
        String image       = imageField.getText().trim();

        return new Offre(0, titre, description, type, prix, dateDebut, dateFin, statut, places, image);
    }

    private boolean validateForm() {
        hideError();
        if (titreField.getText().isBlank()) { showError("Le titre est obligatoire."); return false; }
        if (typeField.getValue() == null) { showError("Sélectionnez un type d'offre."); return false; }
        if (prixField.getText().isBlank()) { showError("Le prix est obligatoire."); return false; }
        try { if (Double.parseDouble(prixField.getText().trim()) < 0) { showError("Prix positif."); return false; } }
        catch (NumberFormatException e) { showError("Prix invalide."); return false; }
        if (placesField.getText().isBlank()) { showError("Nombre de places obligatoire."); return false; }
        try { if (Integer.parseInt(placesField.getText().trim()) < 0) { showError("Places ≥ 0."); return false; } }
        catch (NumberFormatException e) { showError("Nombre de places invalide."); return false; }
        if (statutField.getValue() == null) { showError("Sélectionnez un statut."); return false; }
        if (dateDebutField.getValue() == null) { showError("Date début obligatoire."); return false; }
        if (dateFinField.getValue() == null) { showError("Date fin obligatoire."); return false; }
        if (!dateFinField.getValue().isAfter(dateDebutField.getValue())) { showError("Date fin > début."); return false; }
        return true;
    }

    private void clearForm() {
        titreField.clear(); descriptionField.clear(); prixField.clear(); placesField.clear();
        imageField.clear(); typeField.setValue(null); statutField.setValue(null);
        dateDebutField.setValue(null); dateFinField.setValue(null);
    }

    private void showError(String msg) {
        if (errorLabel != null) { errorLabel.setText("⚠ " + msg); errorLabel.setVisible(true); }
    }

    private void showSuccess(String msg) {
        if (errorLabel != null) { errorLabel.setText("✓ " + msg); errorLabel.setVisible(true); }
    }

    private void hideError() { if (errorLabel != null) { errorLabel.setVisible(false); } }

    private void applyBadgeStyle(Label badge, String statut) {
        badge.getStyleClass().clear();
        switch (statut) {
            case "active"  -> badge.getStyleClass().add("badge-active");
            case "expire"  -> badge.getStyleClass().add("badge-expired");
            case "complet" -> badge.getStyleClass().add("badge-full");
            default       -> badge.getStyleClass().add("badge-inactive");
        }
    }

    private void navigateTo(String fxmlPath, ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        Scene scene = getStage(event).getScene();
        scene.setRoot(root);
    }

    private Stage getStage(ActionEvent event) {
        return (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
    }
}