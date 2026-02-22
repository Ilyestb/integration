package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import services.ServiceOffre;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Label dateLabel;
    @FXML private Label offresCount;
    @FXML private Label eventsCount;

    private final ServiceOffre serviceOffre = new ServiceOffre();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Date du jour
        if (dateLabel != null) {
            String date = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm"));
            dateLabel.setText(date);
        }

        // Nombre d'offres
        if (offresCount != null) {
            try {
                int count = serviceOffre.getAllOffres().size();
                offresCount.setText(String.valueOf(count));
            } catch (SQLException e) {
                offresCount.setText("—");
            }
        }
    }

    // ── Navigation ────────────────────────────────────────────

    @FXML
    private void handleOffres(ActionEvent event) {
        navigateTo("/offre/listoffre.fxml", event);
    }

    @FXML
    private void handleEvents(ActionEvent event) {
        navigateTo("/event/listevent.fxml", event);
    }

    @FXML
    private void handleAddOffre(ActionEvent event) {
        navigateTo("/offre/addoffre.fxml", event);
    }

    @FXML
    private void handleFrontOffres(ActionEvent event) {
        navigateTo("/front/cardoffre.fxml", event);
    }

    @FXML
    private void handleFrontEvents(ActionEvent event) {
        navigateTo("/front/cardevent.fxml", event);
    }



    // ── Helper ────────────────────────────────────────────────

    private void navigateTo(String fxmlPath, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            System.err.println("Erreur navigation vers " + fxmlPath + " : " + e.getMessage());
        }
    }
}