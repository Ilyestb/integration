package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.StackPane;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import java.io.IOException;

public class DashboardBack_OfficeController {

    @FXML public Button btnForum;
    @FXML private Button btnGuides;
    @FXML private Button btnExcursions;
    @FXML private Button btnUtilisateurs;
    @FXML private Button btnReclamations;

    @FXML private Button btnEspaceClient;

    @FXML private StackPane mainContent;

    @FXML
    public void initialize() {


        btnGuides.setOnAction(e -> loadView("GuideLocalBack.fxml"));
        btnExcursions.setOnAction(e -> loadView("ExcursionBack.fxml"));
        btnForum.setOnAction(e -> loadView("forum.fxml"));
        btnUtilisateurs.setOnAction(e -> loadView("UtilisateursBack.fxml"));
        btnReclamations.setOnAction(e -> loadView("ReclamationBack.fxml"));
        btnReclamations.setOnAction(e -> loadView("ReclamationBack.fxml"));



        btnEspaceClient.setOnAction(e -> loadView("DashboardFront_Office.fxml"));




        loadView("GuideLocalBack.fxml");
    }

    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/" + fxmlFile));
            Parent view = loader.load();
            mainContent.getChildren().clear();
            mainContent.getChildren().add(view);

            // Si c'est un AnchorPane, on peut étendre
            if (view instanceof javafx.scene.layout.AnchorPane) {
                javafx.scene.layout.AnchorPane.setTopAnchor(view, 0.0);
                javafx.scene.layout.AnchorPane.setBottomAnchor(view, 0.0);
                javafx.scene.layout.AnchorPane.setLeftAnchor(view, 0.0);
                javafx.scene.layout.AnchorPane.setRightAnchor(view, 0.0);
            }

        } catch (IOException e) {
            System.err.println(" Erreur chargement : " + fxmlFile);
            e.printStackTrace();
        }
    }

}
