package controllers;

import entities.Offre;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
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

public class GestionOffreController implements Initializable {

    @FXML private TextField        titreField;
    @FXML private ComboBox<String> typeField;
    @FXML private TextArea         descriptionField;
    @FXML private TextField        prixField;
    @FXML private TextField        placesField;
    @FXML private ComboBox<String> statutField;
    @FXML private DatePicker       dateDebutField;
    @FXML private DatePicker       dateFinField;
    @FXML private TextField        imageField;
    @FXML private TextField        idField;
    @FXML private Label            idLabel;
    @FXML private Label            statutBadge;
    @FXML private Label            errorLabel;

    private final ServiceOffre serviceOffre = new ServiceOffre();
    private Offre offreEnCours = null;

    private static final String STATUT_ACTIVE  = "active";
    private static final String STATUT_EXPIREE = "expiree";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        typeField.setItems(FXCollections.observableArrayList("voyage", "excursion", "vol"));
        statutField.setItems(FXCollections.observableArrayList(STATUT_ACTIVE, STATUT_EXPIREE));
        hideError();
    }

    public void initData(Offre o) {
        this.offreEnCours = o;
        titreField.setText(o.getTitre());
        typeField.setValue(o.getTypeOffre());
        descriptionField.setText(o.getDescription());
        prixField.setText(String.valueOf(o.getPrix()));
        placesField.setText(String.valueOf(o.getPlacesDisponibles()));
        statutField.setValue(o.getStatut());
        imageField.setText(o.getImage() != null ? o.getImage() : "");
        if (o.getDateDebut() != null) dateDebutField.setValue(o.getDateDebut().toLocalDate());
        if (o.getDateFin()   != null) dateFinField.setValue(o.getDateFin().toLocalDate());
        if (idLabel    != null) idLabel.setText("#" + o.getIdOffre());
        if (idField    != null) idField.setText(String.valueOf(o.getIdOffre()));
        if (statutBadge != null) {
            statutBadge.setText(o.getStatut());
            applyBadgeStyle(statutBadge, o.getStatut());
        }
    }

    @FXML
    private void handleSave(ActionEvent event) {
        if (!validateForm()) return;
        try {
            serviceOffre.ajouter(buildOffreFromForm());
            showSuccess("Offre ajoutée avec succès !");
            clearForm();
            navigateTo("/offre/listoffre.fxml", event);
        } catch (SQLException e) { showError("Erreur base de données : " + e.getMessage());
        } catch (IOException e)  { showError("Erreur de navigation : " + e.getMessage()); }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        if (!validateForm()) return;
        if (offreEnCours == null) { showError("Aucune offre sélectionnée."); return; }
        try {
            Offre o = buildOffreFromForm();
            o = new Offre(offreEnCours.getIdOffre(),
                    o.getTitre(), o.getDescription(), o.getTypeOffre(),
                    o.getPrix(), o.getDateDebut(), o.getDateFin(),
                    o.getStatut(), o.getPlacesDisponibles(), o.getImage());
            serviceOffre.modifier(o);
            showSuccess("Offre modifiée avec succès !");
            navigateTo("/offre/listoffre.fxml", event);
        } catch (SQLException e) { showError("Erreur base de données : " + e.getMessage());
        } catch (IOException e)  { showError("Erreur de navigation : " + e.getMessage()); }
    }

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
                } catch (SQLException e) { showError("Erreur suppression : " + e.getMessage());
                } catch (IOException e)  { showError("Erreur navigation : " + e.getMessage()); }
            }
        });
    }

    @FXML
    private void handleBrowseImage(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une image");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp"));
        File file = fc.showOpenDialog(getStage(event));
        if (file != null) imageField.setText(file.getAbsolutePath());
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try { navigateTo("/offre/listoffre.fxml", event); }
        catch (IOException e) { showError("Erreur navigation : " + e.getMessage()); }
    }

    private Offre buildOffreFromForm() {
        return new Offre(0,
                titreField.getText().trim(),
                descriptionField.getText().trim(),
                typeField.getValue(),
                Double.parseDouble(prixField.getText().trim()),
                Date.valueOf(dateDebutField.getValue()),
                Date.valueOf(dateFinField.getValue()),
                statutField.getValue(),
                Integer.parseInt(placesField.getText().trim()),
                imageField.getText().trim());
    }

    private boolean validateForm() {
        hideError();
        if (titreField.getText().isBlank())   { showError("Le titre est obligatoire.");     return false; }
        if (typeField.getValue() == null)      { showError("Sélectionnez un type d'offre."); return false; }
        if (prixField.getText().isBlank())     { showError("Le prix est obligatoire.");      return false; }
        try { if (Double.parseDouble(prixField.getText().trim()) < 0) { showError("Prix doit être positif."); return false; } }
        catch (NumberFormatException e)        { showError("Prix invalide.");                return false; }
        if (placesField.getText().isBlank())   { showError("Nombre de places obligatoire."); return false; }
        try { if (Integer.parseInt(placesField.getText().trim()) < 0) { showError("Places doit être ≥ 0."); return false; } }
        catch (NumberFormatException e)        { showError("Nombre de places invalide.");    return false; }
        if (statutField.getValue() == null)    { showError("Sélectionnez un statut.");       return false; }
        if (dateDebutField.getValue() == null) { showError("Date début obligatoire.");       return false; }
        if (dateFinField.getValue() == null)   { showError("Date fin obligatoire.");         return false; }
        if (!dateFinField.getValue().isAfter(dateDebutField.getValue()))
        { showError("Date fin doit être après début."); return false; }
        return true;
    }

    private void clearForm() {
        titreField.clear(); descriptionField.clear(); prixField.clear(); placesField.clear();
        imageField.clear(); typeField.setValue(null); statutField.setValue(null);
        dateDebutField.setValue(null); dateFinField.setValue(null);
    }

    private void showError(String msg) {
        if (errorLabel == null) return;
        errorLabel.setText("⚠ " + msg);
        errorLabel.setStyle(
                "-fx-text-fill: #dc2626; -fx-background-color: #fee2e2;" +
                        "-fx-padding: 8 12; -fx-background-radius: 8; -fx-font-size: 12px;");
        errorLabel.setVisible(true); errorLabel.setManaged(true);
    }

    private void showSuccess(String msg) {
        if (errorLabel == null) return;
        errorLabel.setText("✓ " + msg);
        errorLabel.setStyle(
                "-fx-text-fill: #16a34a; -fx-background-color: #dcfce7;" +
                        "-fx-padding: 8 12; -fx-background-radius: 8; -fx-font-size: 12px;");
        errorLabel.setVisible(true); errorLabel.setManaged(true);
    }

    private void hideError() {
        if (errorLabel == null) return;
        errorLabel.setVisible(false); errorLabel.setManaged(false);
    }

    private void applyBadgeStyle(Label badge, String statut) {
        badge.getStyleClass().clear();
        switch (statut) {
            case STATUT_ACTIVE  -> badge.getStyleClass().add("badge-active");
            case STATUT_EXPIREE -> badge.getStyleClass().add("badge-expired");
        }
    }

    private void navigateTo(String fxmlPath, ActionEvent event) throws IOException {
        URL location = getClass().getResource(fxmlPath);
        if (location == null) {
            String stripped = fxmlPath.startsWith("/") ? fxmlPath.substring(1) : fxmlPath;
            location = Thread.currentThread().getContextClassLoader().getResource(stripped);
        }
        if (location == null) throw new IOException("FXML introuvable : " + fxmlPath);
        FXMLLoader loader = new FXMLLoader(location);
        Parent root = loader.load();
        getStage(event).getScene().setRoot(root);
    }

    private Stage getStage(ActionEvent event) {
        return (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
    }
}
