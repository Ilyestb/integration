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
 * Corrections apportées :
 *  1. N'hérite plus de la connexion SQL — délègue à ServiceOffre.
 *  2. Implémente Initializable pour pré-remplir les ComboBox.
 *  3. Ajoute @FXML sur tous les champs liés au FXML.
 *  4. Validation des champs avant insertion / modification.
 *  5. Navigation via FXMLLoader (retour à la liste, etc.).
 *  6. Méthode initData(Offre) pour le mode "modification".
 */
public class GestionOffreController implements Initializable {

    // ── Champs du formulaire ──────────────────────────────────
    @FXML private TextField     titreField;
    @FXML private ComboBox<String> typeField;
    @FXML private TextArea      descriptionField;
    @FXML private TextField     prixField;
    @FXML private TextField     placesField;
    @FXML private ComboBox<String> statutField;
    @FXML private DatePicker    dateDebutField;
    @FXML private DatePicker    dateFinField;
    @FXML private TextField     imageField;

    // ── Utilisé uniquement en mode update ────────────────────
    @FXML private TextField     idField;      // champ caché
    @FXML private Label         idLabel;      // affichage "#12"
    @FXML private Label         statutBadge;

    // ── Feedback utilisateur ──────────────────────────────────
    @FXML private Label errorLabel;

    // ── Service (couche métier) ───────────────────────────────
    private final ServiceOffre serviceOffre = new ServiceOffre();

    // ── Offre en cours d'édition (null = mode ajout) ─────────
    private Offre offreEnCours = null;

    // ─────────────────────────────────────────────────────────
    //  INITIALISATION
    // ─────────────────────────────────────────────────────────

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Remplir les ComboBox
        // ✅ Valeurs identiques à celles de la BDD (colonne type_offre)
        typeField.setItems(FXCollections.observableArrayList(
                "voyage", "excursion", "vol", "hebergement", "circuit", "croisiere"
        ));
        // ✅ Valeurs identiques à celles de la BDD (colonne statut)
        statutField.setItems(FXCollections.observableArrayList(
                "active", "inactive", "expire", "complet"
        ));

        // Cacher le message d'erreur par défaut
        hideError();
    }

    // ─────────────────────────────────────────────────────────
    //  INJECTION DE DONNÉES (mode modification)
    //  Appelé depuis OffreListController après le load du FXML.
    // ─────────────────────────────────────────────────────────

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

        // Afficher l'ID dans le header (updateoffre.fxml)
        if (idLabel  != null) idLabel.setText("#" + o.getIdOffre());
        if (idField  != null) idField.setText(String.valueOf(o.getIdOffre()));
        if (statutBadge != null) {
            statutBadge.setText(o.getStatut());
            applyBadgeStyle(statutBadge, o.getStatut());
        }
    }

    // ─────────────────────────────────────────────────────────
    //  ACTIONS FXML
    // ─────────────────────────────────────────────────────────

    /** Bouton "Enregistrer l'offre" (addoffre.fxml) */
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

    /** Bouton "Enregistrer les modifications" (updateoffre.fxml) */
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

    /** Bouton "Supprimer" (updateoffre.fxml) */
    @FXML
    private void handleDelete(ActionEvent event) {
        if (offreEnCours == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer la suppression");
        confirm.setHeaderText("Supprimer l'offre « " + offreEnCours.getTitre() + " » ?");
        confirm.setContentText("Cette action est irréversible.");
        confirm.getDialogPane().getStylesheets().add(
                getClass().getResource("/styles/main.css").toExternalForm()
        );

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    serviceOffre.supprimer(offreEnCours.getIdOffre());
                    navigateTo("/offre/listoffre.fxml", event);
                } catch (SQLException e) {
                    showError("Erreur suppression : " + e.getMessage());
                } catch (IOException e) {
                    showError("Erreur de navigation : " + e.getMessage());
                }
            }
        });
    }

    /** Bouton "Parcourir" pour choisir une image */
    @FXML
    private void handleBrowseImage(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une image");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")
        );
        File file = fc.showOpenDialog(getStage(event));
        if (file != null) {
            imageField.setText(file.getAbsolutePath());
        }
    }

    /** Bouton "Retour" / "Annuler" */
    @FXML
    private void handleBack(ActionEvent event) {
        try {
            navigateTo("/offre/listoffre.fxml", event);
        } catch (IOException e) {
            showError("Erreur de navigation : " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────
    //  HELPERS PRIVÉS
    // ─────────────────────────────────────────────────────────

    /** Construit un objet Offre depuis les champs du formulaire. */
    private Offre buildOffreFromForm() {
        String titre       = titreField.getText().trim();
        String description = descriptionField.getText().trim();
        String type        = typeField.getValue();
        double prix        = Double.parseDouble(prixField.getText().trim());
        int    places      = Integer.parseInt(placesField.getText().trim());
        String statut      = statutField.getValue();
        Date   dateDebut   = Date.valueOf(dateDebutField.getValue());
        Date   dateFin     = Date.valueOf(dateFinField.getValue());
        String image       = imageField.getText().trim();

        return new Offre(0, titre, description, type, prix, dateDebut, dateFin, statut, places, image);
    }

    /** Valide tous les champs obligatoires. Retourne false si invalide. */
    private boolean validateForm() {
        hideError();

        if (titreField.getText().isBlank()) {
            showError("Le titre est obligatoire.");
            titreField.requestFocus();
            return false;
        }
        if (typeField.getValue() == null) {
            showError("Veuillez sélectionner un type d'offre.");
            return false;
        }
        if (prixField.getText().isBlank()) {
            showError("Le prix est obligatoire.");
            prixField.requestFocus();
            return false;
        }
        try {
            double prix = Double.parseDouble(prixField.getText().trim());
            if (prix < 0) { showError("Le prix doit être positif."); return false; }
        } catch (NumberFormatException e) {
            showError("Le prix doit être un nombre valide (ex: 850.00).");
            prixField.requestFocus();
            return false;
        }
        if (placesField.getText().isBlank()) {
            showError("Le nombre de places est obligatoire.");
            placesField.requestFocus();
            return false;
        }
        try {
            int places = Integer.parseInt(placesField.getText().trim());
            if (places < 0) { showError("Les places disponibles doivent être ≥ 0."); return false; }
        } catch (NumberFormatException e) {
            showError("Le nombre de places doit être un entier valide.");
            placesField.requestFocus();
            return false;
        }
        if (statutField.getValue() == null) {
            showError("Veuillez sélectionner un statut.");
            return false;
        }
        if (dateDebutField.getValue() == null) {
            showError("La date de début est obligatoire.");
            return false;
        }
        if (dateFinField.getValue() == null) {
            showError("La date de fin est obligatoire.");
            return false;
        }
        if (!dateFinField.getValue().isAfter(dateDebutField.getValue())) {
            showError("La date de fin doit être postérieure à la date de début.");
            return false;
        }
        return true;
    }

    private void clearForm() {
        titreField.clear();
        descriptionField.clear();
        prixField.clear();
        placesField.clear();
        imageField.clear();
        typeField.setValue(null);
        statutField.setValue(null);
        dateDebutField.setValue(null);
        dateFinField.setValue(null);
    }

    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText("⚠  " + message);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
            errorLabel.getStyleClass().setAll("label-error");
        }
    }

    private void showSuccess(String message) {
        if (errorLabel != null) {
            errorLabel.setText("✓  " + message);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
            errorLabel.getStyleClass().setAll("label-success");
        }
    }

    private void hideError() {
        if (errorLabel != null) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }

    private void applyBadgeStyle(Label badge, String statut) {
        badge.getStyleClass().clear();
        switch (statut) {
            case "active"   -> badge.getStyleClass().add("badge-active");
            case "expire"   -> badge.getStyleClass().add("badge-expired");
            case "complet"  -> badge.getStyleClass().add("badge-full");
            default         -> badge.getStyleClass().add("badge-inactive");
        }
    }

    /** Navigation : charge un FXML dans la même scène. */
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