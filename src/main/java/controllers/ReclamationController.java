package controllers;

import entities.Reclamation;
import entities.Utilisateur;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import services.ServiceReclamation;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ReclamationController {

    @FXML private GridPane reclamationsGrid;
    @FXML private TextField searchField;
    @FXML private Label totalLabel;
    @FXML private Button ajouterBtn;
    @FXML private Button refreshBtn;

    private ServiceReclamation serviceReclamation;
    private ObservableList<Reclamation> reclamationList;
    private ObservableList<Reclamation> filteredList;
    private Utilisateur currentUser;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ReclamationController() {
        serviceReclamation = new ServiceReclamation();
        reclamationList = FXCollections.observableArrayList();
        filteredList = FXCollections.observableArrayList();
    }

    @FXML
    private void initialize() {
        System.out.println("Initialisation du contrôleur des réclamations");

        // Récupérer l'utilisateur connecté
        if (currentUser == null) {
            currentUser = SessionManager.getCurrentUser();
            if (currentUser != null) {
                chargerReclamations();
            }
        }

        // Listener pour la recherche
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterReclamations(newValue);
        });
    }

    public void setCurrentUser(Utilisateur user) {
        this.currentUser = user;
        System.out.println("Utilisateur connecté: " + (user != null ? user.getEmail() : "null"));
        chargerReclamations();
    }

    private void chargerReclamations() {
        try {
            reclamationList.clear();

            if (currentUser == null) {
                System.err.println("currentUser est null");
                return;
            }

            List<Reclamation> allReclamations = serviceReclamation.afficher();

            // Filtrer pour l'utilisateur connecté
            List<Reclamation> userReclamations = allReclamations.stream()
                    .filter(r -> r.getId_utilisateur() == currentUser.getId())
                    .collect(Collectors.toList());

            reclamationList.addAll(userReclamations);
            filteredList.setAll(reclamationList);
            displayReclamations(filteredList);
            updateTotalLabel();

            System.out.println("Réclamations chargées: " + reclamationList.size());

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger les réclamations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayReclamations(List<Reclamation> reclamationsToShow) {
        if (reclamationsGrid == null) return;

        reclamationsGrid.getChildren().clear();
        int column = 0;
        int row = 0;

        for (Reclamation reclamation : reclamationsToShow) {
            VBox card = createReclamationCard(reclamation);
            reclamationsGrid.add(card, column, row);

            column++;
            if (column > 2) { // 3 cartes par ligne
                column = 0;
                row++;
            }
        }
    }

    private VBox createReclamationCard(Reclamation reclamation) {
        VBox card = new VBox();
        card.getStyleClass().add("reclamation-card");

        HBox header = new HBox();
        header.getStyleClass().add("card-header");
        header.setPadding(new Insets(15, 15, 10, 15));

        Label iconLabel = new Label();
        iconLabel.getStyleClass().add("type-icon");

        switch(reclamation.getType().name().toLowerCase()) {
            case "voyage": iconLabel.setText("✈️"); break;
            case "excursion": iconLabel.setText("🗺️"); break;
            case "reservation": iconLabel.setText("📅"); break;
            case "visa": iconLabel.setText("🛂"); break;
            default: iconLabel.setText("📝");
        }

        Label typeLabel = new Label(reclamation.getType().name());
        typeLabel.getStyleClass().add("type-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statutLabel = new Label(reclamation.getStatut().name().replace("_", " "));
        statutLabel.getStyleClass().addAll("statut-badge-minimal",
                reclamation.getStatut().name().toLowerCase());

        header.getChildren().addAll(iconLabel, typeLabel, spacer, statutLabel);

        VBox content = new VBox(12);
        content.setPadding(new Insets(5, 15, 15, 15));

        HBox sujetRow = new HBox(8);
        sujetRow.setAlignment(Pos.TOP_LEFT);
        Label sujetPrefixLabel = new Label("Sujet :");
        sujetPrefixLabel.getStyleClass().add("info-prefix");
        sujetPrefixLabel.setMinWidth(70);
        Label sujetValueLabel = new Label(reclamation.getSujet());
        sujetValueLabel.getStyleClass().add("sujet-value");
        sujetValueLabel.setWrapText(true);
        sujetRow.getChildren().addAll(sujetPrefixLabel, sujetValueLabel);
        HBox.setHgrow(sujetValueLabel, Priority.ALWAYS);

        HBox typeRow = new HBox(8);
        typeRow.setAlignment(Pos.CENTER_LEFT);
        Label typePrefixLabel = new Label("Type :");
        typePrefixLabel.getStyleClass().add("info-prefix");
        typePrefixLabel.setMinWidth(70);
        Label typeValueLabel = new Label(reclamation.getType().name());
        typeValueLabel.getStyleClass().add("info-value");
        typeRow.getChildren().addAll(typePrefixLabel, typeValueLabel);

        HBox dateRow = new HBox(8);
        dateRow.setAlignment(Pos.CENTER_LEFT);
        Label datePrefixLabel = new Label("Date :");
        datePrefixLabel.getStyleClass().add("info-prefix");
        datePrefixLabel.setMinWidth(70);
        Label dateValueLabel = new Label(reclamation.getDate_reclamation().format(DATE_FORMATTER));
        dateValueLabel.getStyleClass().add("info-value");
        dateRow.getChildren().addAll(datePrefixLabel, dateValueLabel);

        HBox descRow = new HBox(8);
        descRow.setAlignment(Pos.TOP_LEFT);
        Label descPrefixLabel = new Label("Description :");
        descPrefixLabel.getStyleClass().add("info-prefix");
        descPrefixLabel.setMinWidth(70);

        String desc = reclamation.getDescription();
        if (desc.length() > 100) desc = desc.substring(0, 97) + "...";

        Label descValueLabel = new Label(desc);
        descValueLabel.getStyleClass().add("description-value");
        descValueLabel.setWrapText(true);
        descRow.getChildren().addAll(descPrefixLabel, descValueLabel);
        HBox.setHgrow(descValueLabel, Priority.ALWAYS);

        content.getChildren().addAll(sujetRow, typeRow, dateRow, descRow);

        // ✅ NOUVEAU : afficher réponse si traitee
        if (reclamation.getStatut() == Reclamation.StatutReclamation.traitee) {
            String rep = reclamation.getReponse_admin();
            if (rep != null && !rep.isBlank()) {

                VBox repBox = new VBox(6);
                repBox.getStyleClass().add("reponse-box");
                repBox.setPadding(new Insets(12));

                Label repTitle = new Label("✅ Réponse de l'agent");
                repTitle.getStyleClass().add("reponse-title");

                if (reclamation.getDate_reponse() != null) {
                    Label repDate = new Label("📅 " + reclamation.getDate_reponse().format(DATE_FORMATTER));
                    repDate.getStyleClass().add("reponse-date");
                    repBox.getChildren().addAll(repTitle, repDate);
                } else {
                    repBox.getChildren().add(repTitle);
                }

                Label repText = new Label(rep);
                repText.setWrapText(true);
                repText.getStyleClass().add("reponse-text");

                repBox.getChildren().add(repText);
                content.getChildren().add(repBox);
            }
        }

        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(15, 15, 20, 15));

        Button editBtn = new Button("Modifier");
        editBtn.getStyleClass().add("btn-edit-minimal");
        editBtn.setOnAction(e -> handleModifier(reclamation));

        Button deleteBtn = new Button("Supprimer");
        deleteBtn.getStyleClass().add("btn-delete-minimal");
        deleteBtn.setOnAction(e -> {
            try {
                handleSupprimer(reclamation);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        // Optionnel : bloquer modifier/supprimer si déjà traitée
        if (reclamation.getStatut() != Reclamation.StatutReclamation.en_cours) {
              editBtn.setDisable(true);
            //deleteBtn.setDisable(true);
        }

        actions.getChildren().addAll(editBtn, deleteBtn);

        card.getChildren().addAll(header, content, actions);
        return card;
    }

    private void filterReclamations(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            filteredList.setAll(reclamationList);
        } else {
            String lowerSearch = searchText.toLowerCase();
            List<Reclamation> filtered = reclamationList.stream()
                    .filter(r -> r.getSujet().toLowerCase().contains(lowerSearch) ||
                            r.getType().name().toLowerCase().contains(lowerSearch) ||
                            r.getDescription().toLowerCase().contains(lowerSearch))
                    .collect(Collectors.toList());

            filteredList.setAll(filtered);
        }
        displayReclamations(filteredList);
        updateTotalLabel();
    }

    private void updateTotalLabel() {
        totalLabel.setText("Total: " + filteredList.size() + " réclamation(s)");
    }

    @FXML
    private void handleAjouter() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AjouterReclamation.fxml"));
            Parent root = loader.load();

            AjouterReclamationController controller = loader.getController();
            controller.setCurrentUser(currentUser != null ? currentUser : SessionManager.getCurrentUser());
            controller.setParentController(this);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setScene(new Scene(root));
            stage.setTitle("Nouvelle réclamation");
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir le formulaire");
        }
    }

    private void handleModifier(Reclamation reclamation) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AjouterReclamation.fxml"));
            Parent root = loader.load();

            AjouterReclamationController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            controller.setReclamationToEdit(reclamation);
            controller.setParentController(this);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setScene(new Scene(root));
            stage.setTitle("Modifier réclamation");
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir le formulaire");
        }
    }

    private void handleSupprimer(Reclamation reclamation) throws SQLException {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la réclamation");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer cette réclamation ?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            serviceReclamation.supprimer(reclamation.getId_reclamation());
            chargerReclamations();
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Réclamation supprimée avec succès!");
        }
    }

    @FXML
    private void handleRefresh() {
        chargerReclamations();
        searchField.clear();
    }

    public void refreshData() {
        chargerReclamations();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}