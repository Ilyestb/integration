package controllers;

import entities.Event;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import services.HolidayService;
import services.WikipediaService;
import services.ServiceEvent;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Date;
import java.util.ResourceBundle;
import javafx.scene.layout.VBox;

public class GestionEventController implements Initializable {

    @FXML private TextField        titreField;
    @FXML private TextArea         descriptionField;
    @FXML private TextField        lieuField;
    @FXML private TextField        prixField;
    @FXML private TextField        capaciteField;
    @FXML private ComboBox<String> statutField;
    @FXML private DatePicker       dateEventField;
    @FXML private DatePicker       dateFinField;
    @FXML private TextField        imageField;
    @FXML private Label            errorLabel;
    @FXML private Label            holidayLabel;

    @FXML private VBox  wikiBox;
    @FXML private Label wikiTitleLabel;
    @FXML private Label wikiDescLabel;
    @FXML private Label wikiExtractLabel;
    @FXML private Label wikiLinkLabel;

    private final ServiceEvent     serviceEvent   = new ServiceEvent();
    private final WikipediaService wikiService    = new WikipediaService();
    private final HolidayService   holidayService = new HolidayService();
    private Event eventEnCours = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        statutField.getItems().addAll("active", "expire");
        hideError();
        hideWiki();

        if (lieuField != null) {
            lieuField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
                if (!isNowFocused && !lieuField.getText().isBlank())
                    searchWikipedia(lieuField.getText());
            });
        }

        if (dateEventField != null) {
            dateEventField.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal == null) { setHolidayLabel("", false); return; }
                new Thread(() -> {
                    HolidayService.HolidayResult r = holidayService.checkHoliday(
                            newVal.getYear(), newVal.getMonthValue(), newVal.getDayOfMonth());
                    javafx.application.Platform.runLater(() ->
                            setHolidayLabel(r.message, r.isHoliday));
                }).start();
            });
        }
    }

    public void initData(Event e) {
        this.eventEnCours = e;
        titreField.setText(e.getTitre());
        descriptionField.setText(e.getDescription());
        lieuField.setText(e.getLieu());
        prixField.setText(String.valueOf(e.getPrix()));
        capaciteField.setText(String.valueOf(e.getCapacite()));
        statutField.setValue(e.getStatut());
        imageField.setText(e.getImage() != null ? e.getImage() : "");
        if (e.getDateEvent() != null) dateEventField.setValue(e.getDateEvent().toLocalDate());
        if (e.getDateFin()   != null) dateFinField.setValue(e.getDateFin().toLocalDate());
        if (e.getLieu() != null && !e.getLieu().isBlank()) searchWikipedia(e.getLieu());
    }

    private void searchWikipedia(String lieu) {
        showWiki();
        if (wikiExtractLabel != null) {
            wikiExtractLabel.setText("🔍 Recherche Wikipedia...");
            wikiExtractLabel.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");
        }
        new Thread(() -> {
            WikipediaService.WikiResult result = wikiService.search(lieu);
            javafx.application.Platform.runLater(() -> displayWikiResult(result));
        }).start();
    }

    @FXML
    private void handleSearchWiki(ActionEvent e) {
        if (!lieuField.getText().isBlank()) searchWikipedia(lieuField.getText());
    }

    private void displayWikiResult(WikipediaService.WikiResult result) {
        showWiki();
        if (!result.found) {
            if (wikiExtractLabel != null) {
                wikiExtractLabel.setText(result.message);
                wikiExtractLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 11px;");
            }
            return;
        }
        if (wikiTitleLabel != null) {
            wikiTitleLabel.setText("📖 " + result.title);
            // thème clair — bleu
            wikiTitleLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: 700; -fx-text-fill: #3b82f6;");
            wikiTitleLabel.setVisible(true); wikiTitleLabel.setManaged(true);
        }
        if (wikiDescLabel != null && result.description != null) {
            wikiDescLabel.setText(result.description);
            wikiDescLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
            wikiDescLabel.setVisible(true); wikiDescLabel.setManaged(true);
        }
        if (wikiExtractLabel != null && result.extract != null) {
            wikiExtractLabel.setText(result.extract);
            // thème clair — texte sombre
            wikiExtractLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #334155; -fx-padding: 6 0;");
            wikiExtractLabel.setVisible(true); wikiExtractLabel.setManaged(true);
        }
        if (wikiLinkLabel != null && result.pageUrl != null) {
            wikiLinkLabel.setText("🔗 Voir sur Wikipedia");
            wikiLinkLabel.setStyle("-fx-text-fill: #3b82f6; -fx-font-size: 11px; -fx-cursor: hand; -fx-underline: true;");
            wikiLinkLabel.setOnMouseClicked(ev -> {
                try { java.awt.Desktop.getDesktop().browse(new java.net.URI(result.pageUrl)); }
                catch (Exception ex) { System.err.println("Lien non ouvert : " + ex.getMessage()); }
            });
            wikiLinkLabel.setVisible(true); wikiLinkLabel.setManaged(true);
        }
        if (descriptionField != null && (descriptionField.getText() == null
                || descriptionField.getText().isBlank()) && result.extractFull != null) {
            String desc = result.extractFull.length() > 300
                    ? result.extractFull.substring(0, 300) + "..." : result.extractFull;
            descriptionField.setText(desc);
        }
    }

    private void showWiki() {
        if (wikiBox != null) { wikiBox.setVisible(true); wikiBox.setManaged(true); }
    }
    private void hideWiki() {
        if (wikiBox != null) { wikiBox.setVisible(false); wikiBox.setManaged(false); }
    }

    @FXML
    private void handleSave(ActionEvent event) {
        if (!validateForm()) return;
        try {
            serviceEvent.ajouter(buildEventFromForm());
            navigateTo("/event/listevent.fxml", event);
        } catch (Exception ex) { showError("Erreur : " + ex.getMessage()); }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        if (!validateForm()) return;
        if (eventEnCours == null) { showError("Aucun événement sélectionné."); return; }
        try {
            Event e = buildEventFromForm();
            e.setIdEvent(eventEnCours.getIdEvent());
            serviceEvent.modifier(e);
            navigateTo("/event/listevent.fxml", event);
        } catch (Exception ex) { showError("Erreur : " + ex.getMessage()); }
    }

    @FXML private void handleBack(ActionEvent event) {
        try { navigateTo("/event/listevent.fxml", event); }
        catch (IOException e) { showError("Erreur navigation."); }
    }

    @FXML
    private void handleBrowseImage(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une image");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = fc.showOpenDialog(getStage(event));
        if (file != null) imageField.setText(file.getAbsolutePath());
    }

    private Event buildEventFromForm() {
        return new Event(0,
                titreField.getText().trim(), descriptionField.getText().trim(),
                lieuField.getText().trim(), Date.valueOf(dateEventField.getValue()),
                dateFinField.getValue() != null ? Date.valueOf(dateFinField.getValue()) : null,
                Integer.parseInt(capaciteField.getText().trim()),
                Double.parseDouble(prixField.getText().trim()),
                statutField.getValue(), imageField.getText().trim());
    }

    private boolean validateForm() {
        hideError();
        if (titreField.getText().isBlank())    { showError("Titre obligatoire.");          return false; }
        if (lieuField.getText().isBlank())     { showError("Lieu obligatoire.");            return false; }
        if (dateEventField.getValue() == null) { showError("Date événement obligatoire."); return false; }
        if (statutField.getValue() == null)    { showError("Statut obligatoire.");          return false; }
        try { Double.parseDouble(prixField.getText().trim()); }
        catch (NumberFormatException e)        { showError("Prix invalide.");               return false; }
        try { Integer.parseInt(capaciteField.getText().trim()); }
        catch (NumberFormatException e)        { showError("Capacité invalide.");           return false; }
        return true;
    }

    private void setHolidayLabel(String text, boolean isWarning) {
        if (holidayLabel == null) return;
        holidayLabel.setText(text);
        holidayLabel.setStyle(isWarning
                // thème clair orange warning
                ? "-fx-text-fill: #ca8a04; -fx-font-size: 12px; -fx-font-weight: 700;" +
                "-fx-padding: 6 12; -fx-background-color: #fef9c3; -fx-background-radius: 6;"
                // thème clair vert succès
                : "-fx-text-fill: #16a34a; -fx-font-size: 11px; -fx-padding: 4 12;" +
                "-fx-background-color: #dcfce7; -fx-background-radius: 6;");
        holidayLabel.setVisible(!text.isEmpty());
        holidayLabel.setManaged(!text.isEmpty());
    }

    private void showError(String msg) {
        if (errorLabel == null) return;
        errorLabel.setText("⚠ " + msg);
        errorLabel.setStyle(
                "-fx-text-fill: #dc2626; -fx-background-color: #fee2e2;" +
                        "-fx-padding: 8 12; -fx-background-radius: 8; -fx-font-size: 12px;");
        errorLabel.setVisible(true); errorLabel.setManaged(true);
    }

    private void hideError() {
        if (errorLabel == null) return;
        errorLabel.setVisible(false); errorLabel.setManaged(false);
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
