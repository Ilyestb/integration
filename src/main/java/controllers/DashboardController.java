package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import services.ServiceEvent;
import services.ServiceOffre;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Label dateLabel;
    @FXML private Label offresCount;
    @FXML private Label eventsCount;

    private final ServiceOffre serviceOffre = new ServiceOffre();
    private final ServiceEvent serviceEvent = new ServiceEvent();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (dateLabel != null) {
            String today = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("dd MMMM yyyy", java.util.Locale.FRENCH));
            dateLabel.setText("📅 " + today);
        }
        try {
            int nbOffres = serviceOffre.getAllOffres().size();
            int nbEvents = serviceEvent.getAllEvents().size();
            if (offresCount != null) offresCount.setText(String.valueOf(nbOffres));
            if (eventsCount != null) eventsCount.setText(String.valueOf(nbEvents));
        } catch (Exception e) {
            System.err.println("Erreur chargement dashboard : " + e.getMessage());
        }
    }

    @FXML private void handleOffres(ActionEvent e)       { navigateTo("/offre/listoffre.fxml", e); }
    @FXML private void handleEvents(ActionEvent e)       { navigateTo("/event/listevent.fxml", e); }
    @FXML private void handleAddOffre(ActionEvent e)     { navigateTo("/offre/addoffre.fxml", e); }
    @FXML private void handleStatistiques(ActionEvent e) { navigateTo("/statistique.fxml", e); }
    @FXML private void handleFrontOffres(ActionEvent e)  { navigateTo("/front/cardoffre.fxml", e); }
    @FXML private void handleFrontEvents(ActionEvent e)  { navigateTo("/front/cardevent.fxml", e); }

    private void navigateTo(String path, ActionEvent event) {
        URL location = getClass().getResource(path);
        if (location == null) {
            String stripped = path.startsWith("/") ? path.substring(1) : path;
            location = Thread.currentThread().getContextClassLoader().getResource(stripped);
        }
        if (location == null) { showError("Fichier FXML introuvable : " + path); return; }
        try {
            FXMLLoader loader = new FXMLLoader(location);
            Parent root = loader.load();
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException ex) {
            showError("Erreur lors du chargement de : " + path + "\n" + ex.getMessage());
        }
    }

    private void showError(String message) {
        System.err.println("[DashboardController] " + message);
        Alert a = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        a.setTitle("Erreur navigation"); a.setHeaderText(null); a.showAndWait();
    }

}
