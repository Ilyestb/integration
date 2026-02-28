package tests;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.scene.control.Button;

public class MainFXML extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            // Charger la scène principale
            Parent root = FXMLLoader.load(getClass().getResource("/Login.fxml"));
            Scene scene = new Scene(root);

            // Associer le titre et ajouter la scène au stage principal
            primaryStage.setTitle("TravelEase");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);

            // Gérer l'action du bouton "Espace Client"
            // Button btnEspaceClient = (Button) scene.lookup("#btnEspaceClient");
            // btnEspaceClient.setOnAction(e -> openDashboardClientWindow());

            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Méthode pour ouvrir une nouvelle fenêtre (Stage)
    private void openDashboardClientWindow() {
        try {
            // Charger le fichier FXML pour le DashboardClient
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DashboardFront_Office.fxml"));
            Parent root = loader.load();

            // Créer une nouvelle scène
            Stage stage = new Stage();
            Scene scene = new Scene(root);

            // Appliquer la scène et ouvrir la nouvelle fenêtre
            stage.setScene(scene);
            stage.setTitle("Dashboard Client");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}