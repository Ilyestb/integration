package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;

public class NavbarController {

    // Chaque bouton doit passer l'événement pour récupérer le Stage actuel
    @FXML
    private void goToOffres(ActionEvent event) {
        loadPage("/offres.fxml", "Liste des Offres", event);
    }

    @FXML
    private void goToGestionOffres(ActionEvent event) {
        loadPage("/gestion_offre.fxml", "Gestion des Offres", event);
    }

    @FXML
    private void goToGestionPromo(ActionEvent event) {
        loadPage("/gestion_promo.fxml", "Gestion des Promotions", event);
    }

    private void loadPage(String fxmlPath, String title, ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow(); // récupère le Stage actuel depuis le bouton
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
