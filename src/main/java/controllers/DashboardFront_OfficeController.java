package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class DashboardFront_OfficeController {

    @FXML private StackPane contentArea;

    @FXML
    public void initialize() {

        loadView("ExcursionsFront.fxml");
    }

    // ======== Actions appelées par onAction dans le FXML ========

    @FXML
    private void showDashboard() {
        loadView("DashboardHomeClient.fxml"); // crée ce fichier si tu veux une page accueil
    }

    @FXML
    private void showExcursions() {
        loadView("ExcursionsFront.fxml");
    }

    @FXML
    private void showForum() {
        loadView("Forum.fxml");
    }

    @FXML
    private void showReclamations() {
        loadView("Reclamation.fxml");
    }



    @FXML
    private void logout() {
        // Redirection vers login (ou autre)
        loadView("Login.fxml");

        // Si tu veux changer toute la scène (plus propre pour logout), dis-moi et je te donne la version.
    }

    // ======== Méthode de chargement (même principe que ton exemple) ========
    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/" + fxmlFile));
            Parent view = loader.load();

            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);

            // Étendre si AnchorPane
            if (view instanceof javafx.scene.layout.AnchorPane) {
                javafx.scene.layout.AnchorPane.setTopAnchor(view, 0.0);
                javafx.scene.layout.AnchorPane.setBottomAnchor(view, 0.0);
                javafx.scene.layout.AnchorPane.setLeftAnchor(view, 0.0);
                javafx.scene.layout.AnchorPane.setRightAnchor(view, 0.0);
            }

        } catch (IOException e) {
            System.err.println("Erreur chargement : " + fxmlFile);
            e.printStackTrace();
        } catch (NullPointerException e) {
            System.err.println("FXML introuvable : /" + fxmlFile + " (verifie resources)");
            e.printStackTrace();
        }
    }
}