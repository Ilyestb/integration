package controllers;

import entities.Reclamation;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import services.ServiceReclamation;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class ReclamationBackController {

    // FXML Elements
    @FXML private FlowPane reclamationsGrid;
    @FXML private VBox noResultsBox;

    // Stats labels
    @FXML private Label totalLabel;
    @FXML private Label enCoursLabel;
    @FXML private Label traiteeLabel;
    @FXML private Label rejeteeLabel;

    // Filter controls
    @FXML private ComboBox<String> typeFilter;
    @FXML private ComboBox<String> statutFilter;
    @FXML private DatePicker dateDebutFilter;
    @FXML private DatePicker dateFinFilter;

    // Detail panel controls
    @FXML private VBox emptyDetailsBox;
    @FXML private VBox detailsBox;
    @FXML private Label detailStatutBadge;
    @FXML private Label detailDate;
    @FXML private Label detailSujet;
    @FXML private Label detailType;
    @FXML private Label detailUser;
    @FXML private TextArea detailDescription;
    @FXML private ComboBox<String> statutComboBox;
    @FXML private TextArea reponseTextArea;
    @FXML private Label messageLabel;

    // Data
    private final ObservableList<Reclamation> allReclamations = FXCollections.observableArrayList();
    private Reclamation selectedReclamation;

    // Services
    private final ServiceReclamation service = new ServiceReclamation();

    // Formatters
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter CARD_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy");

    @FXML
    public void initialize() {
        setupFilters();
        setupDetailPanel();
        loadAllReclamations();
    }

    private void setupFilters() {
        // Type filter
        ObservableList<String> types = FXCollections.observableArrayList();
        types.add("Tous");
        for (Reclamation.TypeReclamation type : Reclamation.TypeReclamation.values()) {
            types.add(type.name());
        }
        typeFilter.setItems(types);
        typeFilter.setValue("Tous");

        // Status filter
        ObservableList<String> statuses = FXCollections.observableArrayList();
        statuses.add("Tous");
        for (Reclamation.StatutReclamation statut : Reclamation.StatutReclamation.values()) {
            statuses.add(statut.name());
        }
        statutFilter.setItems(statuses);
        statutFilter.setValue("Tous");

        // Status combo in detail panel
        ObservableList<String> statutItems = FXCollections.observableArrayList();
        for (Reclamation.StatutReclamation statut : Reclamation.StatutReclamation.values()) {
            statutItems.add(statut.name());
        }
        statutComboBox.setItems(statutItems);
    }

    private void setupDetailPanel() {
        // IMPORTANT: visible + managed ensemble
        emptyDetailsBox.setVisible(true);
        emptyDetailsBox.setManaged(true);

        detailsBox.setVisible(false);
        detailsBox.setManaged(false);

        messageLabel.setText("");
    }

    private void loadAllReclamations() {
        try {
            List<Reclamation> list = service.afficher();
            allReclamations.setAll(list);
            updateStats();
            displayReclamations(allReclamations);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les réclamations: " + e.getMessage());
        }
    }

    private void updateStats() {
        totalLabel.setText(String.valueOf(allReclamations.size()));

        long enCours = allReclamations.stream()
                .filter(r -> r != null && r.getStatut() == Reclamation.StatutReclamation.en_cours)
                .count();
        long traitee = allReclamations.stream()
                .filter(r -> r != null && r.getStatut() == Reclamation.StatutReclamation.traitee)
                .count();
        long rejetee = allReclamations.stream()
                .filter(r -> r != null && r.getStatut() == Reclamation.StatutReclamation.rejetee)
                .count();

        enCoursLabel.setText(String.valueOf(enCours));
        traiteeLabel.setText(String.valueOf(traitee));
        rejeteeLabel.setText(String.valueOf(rejetee));
    }

    private void displayReclamations(List<Reclamation> reclamations) {
        reclamationsGrid.getChildren().clear();

        if (reclamations == null || reclamations.isEmpty()) {
            noResultsBox.setVisible(true);
            noResultsBox.setManaged(true);
            return;
        }

        noResultsBox.setVisible(false);
        noResultsBox.setManaged(false);

        for (Reclamation r : reclamations) {
            if (r != null) {
                VBox card = createReclamationCard(r);
                reclamationsGrid.getChildren().add(card);
            }
        }
    }

    private VBox createReclamationCard(Reclamation r) {
        VBox card = new VBox(12);
        card.getStyleClass().add("reclamation-card");
        card.setPrefWidth(280);
        card.setPrefHeight(220);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-radius: 10; -fx-background-radius: 10;");

        card.setOnMouseClicked(e -> selectReclamation(r));

        String statutText = r.getStatut() != null ? r.getStatut().name().toUpperCase() : "INCONNU";
        Label statusBadge = new Label(statutText);
        statusBadge.setStyle(getStatusStyle(r.getStatut()));
        statusBadge.setAlignment(Pos.CENTER);
        statusBadge.setMaxWidth(Double.MAX_VALUE);
        statusBadge.setPadding(new Insets(5, 0, 5, 0));

        String sujetText = r.getSujet() != null ? r.getSujet() : "Sans sujet";
        Label subject = new Label(sujetText);
        subject.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c3e50;");
        subject.setWrapText(true);

        String typeText = r.getType() != null ? "📌 " + r.getType().name() : "📌 Non spécifié";
        Label type = new Label(typeText);
        type.setStyle("-fx-text-fill: #7f8c8d;");

        Label user = new Label("👤 " + getUtilisateurInfo(r));
        user.setStyle("-fx-text-fill: #7f8c8d;");

        String dateStr = "📅 Date inconnue";
        if (r.getDate_reclamation() != null) {
            dateStr = "📅 " + r.getDate_reclamation().format(CARD_DATE_FORMATTER);
        }
        Label date = new Label(dateStr);
        date.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11px;");

        String descText = r.getDescription() != null ? r.getDescription() : "Aucune description";
        if (descText.length() > 60) descText = descText.substring(0, 60) + "...";
        Label description = new Label(descText);
        description.setStyle("-fx-text-fill: #34495e;");
        description.setWrapText(true);

        card.getChildren().addAll(statusBadge, subject, type, user, date, description);
        return card;
    }

    private String getStatusStyle(Reclamation.StatutReclamation statut) {
        if (statut == null) {
            return "-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;";
        }
        return switch (statut) {
            case en_cours -> "-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;";
            case traitee -> "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;";
            case rejetee -> "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;";
        };
    }

    private String getUtilisateurInfo(Reclamation r) {
        try {
            if (r.getUtilisateur() != null) {
                String prenom = r.getUtilisateur().getPrenom() != null ? r.getUtilisateur().getPrenom() : "";
                String nom = r.getUtilisateur().getNom() != null ? r.getUtilisateur().getNom() : "";
                String full = (prenom + " " + nom).trim();
                if (!full.isEmpty()) return full;
            }
            return "ID: " + r.getId_utilisateur();
        } catch (Exception e) {
            return "Utilisateur inconnu";
        }
    }

    private void selectReclamation(Reclamation r) {
        selectedReclamation = r;

        // IMPORTANT: visible + managed ensemble
        emptyDetailsBox.setVisible(false);
        emptyDetailsBox.setManaged(false);

        detailsBox.setVisible(true);
        detailsBox.setManaged(true);

        if (r.getStatut() != null) {
            detailStatutBadge.setText(r.getStatut().name().toUpperCase());
            detailStatutBadge.setStyle(getStatusStyle(r.getStatut()));
        } else {
            detailStatutBadge.setText("INCONNU");
            detailStatutBadge.setStyle(getStatusStyle(null));
        }

        detailDate.setText(r.getDate_reclamation() != null ? r.getDate_reclamation().format(DATE_FORMATTER) : "Date inconnue");
        detailSujet.setText(r.getSujet() != null ? r.getSujet() : "Sans sujet");
        detailType.setText(r.getType() != null ? r.getType().name() : "Non spécifié");
        detailUser.setText(getUtilisateurInfo(r));
        detailDescription.setText(r.getDescription() != null ? r.getDescription() : "Aucune description");

        statutComboBox.setValue(r.getStatut() != null ? r.getStatut().name() : null);
        reponseTextArea.clear();
        messageLabel.setText("");
    }

    @FXML
    private void handleRefresh() {
        loadAllReclamations();
        clearSelection();
    }

    @FXML
    private void handleApplyFilters() {
        List<Reclamation> filtered = allReclamations.stream()
                .filter(r -> r != null)
                .filter(r -> typeFilter.getValue().equals("Tous") ||
                        (r.getType() != null && r.getType().name().equals(typeFilter.getValue())))
                .filter(r -> statutFilter.getValue().equals("Tous") ||
                        (r.getStatut() != null && r.getStatut().name().equals(statutFilter.getValue())))
                .filter(r -> {
                    if (dateDebutFilter.getValue() == null || r.getDate_reclamation() == null) return true;
                    LocalDate d = r.getDate_reclamation().toLocalDate();
                    return !d.isBefore(dateDebutFilter.getValue());
                })
                .filter(r -> {
                    if (dateFinFilter.getValue() == null || r.getDate_reclamation() == null) return true;
                    LocalDate d = r.getDate_reclamation().toLocalDate();
                    return !d.isAfter(dateFinFilter.getValue());
                })
                .collect(Collectors.toList());

        displayReclamations(filtered);
    }

    @FXML
    private void handleResetFilters() {
        typeFilter.setValue("Tous");
        statutFilter.setValue("Tous");
        dateDebutFilter.setValue(null);
        dateFinFilter.setValue(null);
        displayReclamations(allReclamations);
    }

    @FXML
    private void handleClearResponse() {
        reponseTextArea.clear();
        messageLabel.setText("");
    }

    @FXML
    private void handleEnvoyer() {
        if (selectedReclamation == null) {
            showMessage("Veuillez sélectionner une réclamation", "error");
            return;
        }

        String reponse = reponseTextArea.getText();
        if (reponse == null || reponse.trim().isEmpty()) {
            showMessage("La réponse ne peut pas être vide", "error");
            return;
        }

        String statutStr = statutComboBox.getValue();
        if (statutStr == null || statutStr.isEmpty()) {
            showMessage("Veuillez sélectionner un statut", "error");
            return;
        }

        try {
            Reclamation.StatutReclamation nouveauStatut = Reclamation.StatutReclamation.valueOf(statutStr);

            service.repondre(selectedReclamation.getId_reclamation(), reponse, nouveauStatut);
            selectedReclamation.setStatut(nouveauStatut);

            loadAllReclamations();
            selectReclamation(selectedReclamation);

            showMessage("✅ Réponse envoyée avec succès", "success");

            PauseTransition delay = new PauseTransition(Duration.seconds(2));
            delay.setOnFinished(e -> reponseTextArea.clear());
            delay.play();

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Erreur lors de l'envoi: " + e.getMessage(), "error");
        } catch (IllegalArgumentException e) {
            showMessage("Statut invalide", "error");
        }
    }

    private void clearSelection() {
        selectedReclamation = null;

        emptyDetailsBox.setVisible(true);
        emptyDetailsBox.setManaged(true);

        detailsBox.setVisible(false);
        detailsBox.setManaged(false);

        messageLabel.setText("");
        reponseTextArea.clear();
    }

    private void showMessage(String message, String type) {
        messageLabel.setText(message);
        if ("success".equals(type)) {
            messageLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        } else {
            messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}