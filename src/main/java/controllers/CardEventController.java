package controllers;

import entities.Event;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import services.ServiceEvent;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CardEventController implements Initializable {

    @FXML private FlowPane cardsContainer;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterField;
    @FXML private Label countLabel;

    private final ServiceEvent serviceEvent = new ServiceEvent();
    private List<Event> allEvents;
    private String currentFilter = "Tous";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (filterField != null) {
            filterField.getItems().addAll("Tous", "Active", "Expiré");
            filterField.setValue("Tous");
            filterField.setOnAction(e -> {
                currentFilter = filterField.getValue();
                applyFilter();
            });
        }
        if (searchField != null) {
            searchField.textProperty().addListener((obs, o, n) -> applyFilter());
        }
        loadCards();
    }

    private void loadCards() {
        try {
            allEvents = serviceEvent.getAllEvents();
            applyFilter();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void applyFilter() {
        if (allEvents == null) return;
        String search = searchField != null ? searchField.getText().toLowerCase().trim() : "";
        LocalDate today = LocalDate.now();

        List<Event> filtered = allEvents.stream()
                .filter(e -> search.isEmpty()
                        || (e.getTitre() != null && e.getTitre().toLowerCase().contains(search))
                        || (e.getLieu()  != null && e.getLieu().toLowerCase().contains(search)))
                .filter(e -> {
                    String statut = getStatut(e, today);
                    if ("Tous".equals(currentFilter))    return true;
                    if ("Active".equals(currentFilter))  return "Active".equalsIgnoreCase(statut);
                    if ("Expiré".equals(currentFilter))  return "Expiré".equalsIgnoreCase(statut);
                    return true;
                })
                .collect(Collectors.toList());

        renderCards(filtered);
    }

    private String getStatut(Event e, LocalDate today) {
        if (e.getDateFin() == null) return "Expiré";
        return e.getDateFin().toLocalDate().isBefore(today) ? "Expiré" : "Active";
    }

    private void renderCards(List<Event> events) {
        cardsContainer.getChildren().clear();
        if (countLabel != null)
            countLabel.setText(events.size() + " événement" + (events.size() > 1 ? "s" : "") + " disponibles");
        for (Event e : events)
            cardsContainer.getChildren().add(buildCard(e));
    }

    // ══════════════════════════════════════════════════════
    //  CARD — même design que les cartes offres
    // ══════════════════════════════════════════════════════
    private VBox buildCard(Event e) {

        // ── IMAGE + BADGES ────────────────────────────────
        StackPane header = new StackPane();
        header.setPrefHeight(190);
        header.setStyle("-fx-background-color: linear-gradient(to bottom right, #2c3e50, #3498db);");

        if (e.getImagePath() != null && !e.getImagePath().isEmpty()) {
            try {
                Image img = new Image("file:" + e.getImagePath(), 340, 190, false, true);
                ImageView imgView = new ImageView(img);
                imgView.setFitWidth(340);
                imgView.setFitHeight(190);
                imgView.setPreserveRatio(false);
                header.getChildren().add(imgView);
            } catch (Exception ex) {
                System.err.println("Erreur image : " + ex.getMessage());
            }
        }

        // Badge type (lieu utilisé comme catégorie)
        Label badgeLieu = new Label(e.getLieu() != null ? e.getLieu() : "événement");
        badgeLieu.setStyle(
                "-fx-background-color: rgba(0,0,0,0.55); -fx-text-fill: white;" +
                        "-fx-font-size: 10px; -fx-padding: 3 10; -fx-background-radius: 6; -fx-font-weight: 700;");
        StackPane.setAlignment(badgeLieu, Pos.TOP_LEFT);
        badgeLieu.setTranslateX(12);
        badgeLieu.setTranslateY(12);

        // Badge statut
        String statut  = getStatut(e, LocalDate.now());
        boolean active = "Active".equalsIgnoreCase(statut);
        Label badgeStatut = new Label("● " + statut);
        badgeStatut.setStyle(
                "-fx-background-color: " + (active ? "#dcfce7" : "#fee2e2") + ";" +
                        "-fx-text-fill: "        + (active ? "#16a34a" : "#dc2626") + ";" +
                        "-fx-font-size: 10px; -fx-padding: 4 12; -fx-background-radius: 20; -fx-font-weight: 700;");
        StackPane.setAlignment(badgeStatut, Pos.TOP_RIGHT);
        badgeStatut.setTranslateX(-12);
        badgeStatut.setTranslateY(12);

        header.getChildren().addAll(badgeLieu, badgeStatut);

        // ── TITRE + DESCRIPTION ───────────────────────────
        Label titre = new Label(e.getTitre());
        titre.setStyle("-fx-font-size: 15px; -fx-font-weight: 700; -fx-text-fill: #2c3e50;");
        titre.setWrapText(true);

        Label desc = new Label(e.getDescription() != null ? e.getDescription() : "");
        desc.setWrapText(true);
        desc.setMaxHeight(36);
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (active ? "#3498db" : "#7f8c8d") + ";");

        // ── DATES + PLACES ────────────────────────────────
        HBox infoRow = new HBox(16);
        infoRow.setStyle("-fx-padding: 8 0 4 0;");

        VBox vDebut = infoInfo("DÉBUT",
                e.getDateEvent() != null ? e.getDateEvent().toString() : "—");
        VBox vFin   = infoInfo("FIN",
                e.getDateFin()   != null ? e.getDateFin().toString()   : "—");
        VBox vCap   = infoInfo("CAPACITÉ",
                e.getCapacite() + " places");
        VBox vLieu  = infoInfo("LIEU",
                e.getLieu() != null ? e.getLieu() : "—");

        infoRow.getChildren().addAll(vDebut, vFin, vCap, vLieu);

        // ── PRIX + BOUTON RÉSERVER ────────────────────────
        Label prixLabel = new Label("À PARTIR DE");
        prixLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #7f8c8d; -fx-font-weight: 700;");

        Label prix = new Label(String.format("%.0f TND", e.getPrix()));
        prix.setStyle("-fx-font-size: 22px; -fx-font-weight: 700; -fx-text-fill: #2c3e50;");

        VBox prixBox = new VBox(2, prixLabel, prix);

        Button btnReserver = new Button("Réserver →");
        btnReserver.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 13px;" +
                        "-fx-font-weight: 700; -fx-padding: 10 22; -fx-background-radius: 10; -fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(52,152,219,0.35), 8, 0, 0, 3);");
        btnReserver.setOnAction(ev -> handleReserver(e, ev));

        // Désactiver si expiré
        if (!active) {
            btnReserver.setDisable(true);
            btnReserver.setStyle(
                    "-fx-background-color: #bdc3c7; -fx-text-fill: white; -fx-font-size: 13px;" +
                            "-fx-padding: 10 22; -fx-background-radius: 10; -fx-cursor: default;");
        }

        HBox bottomRow = new HBox();
        bottomRow.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        bottomRow.getChildren().addAll(prixBox, spacer, btnReserver);
        bottomRow.setStyle("-fx-padding: 8 0 0 0;");

        // ── ASSEMBLAGE CONTENU ────────────────────────────
        VBox content = new VBox(8, titre, desc, infoRow, new Separator(), bottomRow);
        content.setStyle("-fx-padding: 16; -fx-background-color: white;");

        // ── CARTE COMPLÈTE ────────────────────────────────
        VBox card = new VBox(header, content);
        card.setPrefWidth(340);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-width: 1;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 12, 0, 0, 4);");

        // Hover effect
        card.setOnMouseEntered(ev -> card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #3498db;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-width: 1;" +
                        "-fx-effect: dropshadow(gaussian, rgba(52,152,219,0.2), 16, 0, 0, 6);"));
        card.setOnMouseExited(ev -> card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-width: 1;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 12, 0, 0, 4);"));

        return card;
    }

    // ── Helper : bloc info (label + valeur) ──────────────
    private VBox infoInfo(String label, String valeur) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 8px; -fx-text-fill: #7f8c8d; -fx-font-weight: 700;");
        Label val = new Label(valeur);
        val.setStyle("-fx-font-size: 11px; -fx-text-fill: #2c3e50; -fx-font-weight: 600;");
        return new VBox(2, lbl, val);
    }

    // ── Réservation ──────────────────────────────────────
    @FXML
    private void handleReserver(Event event, ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/reservationconfirm.fxml"));
            Parent root = loader.load();
            ReservationConfirmController ctrl = loader.getController();
            ctrl.initData(event);
            Stage stage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Erreur réservation : " + e.getMessage(), ButtonType.OK).showAndWait();
        }
    }

    // ── Navigation ───────────────────────────────────────
    @FXML private void handleGoDashboard(ActionEvent e) { navigateTo("/dashboard.fxml", e); }
    @FXML private void handleGoOffres(ActionEvent e)    { navigateTo("/front/cardoffre.fxml", e); }

    private void navigateTo(String path, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            ((Stage)((javafx.scene.Node) event.getSource()).getScene().getWindow())
                    .getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}