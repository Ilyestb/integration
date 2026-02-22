package controllers;

import entities.Event;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import services.ServiceEvent;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CardEventController implements Initializable {

    @FXML private FlowPane  cardsContainer;
    @FXML private TextField searchField;
    @FXML private Label     countLabel;

    private final ServiceEvent serviceEvent = new ServiceEvent();
    private List<Event> allEvents;
    private String currentFilter = "Tous";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (searchField != null)
            searchField.textProperty().addListener((obs, o, n) -> applyFilter());
        loadCards();
    }

    private void loadCards() {
        try {
            allEvents = serviceEvent.getAllEvents();
            renderCards(allEvents);
        } catch (SQLException e) {
            System.err.println("Erreur chargement events : " + e.getMessage());
        }
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        // Le texte du bouton cliqué = filtre
        if (event.getSource() instanceof Button btn) {
            currentFilter = btn.getText();
        }
        applyFilter();
    }

    private void applyFilter() {
        if (allEvents == null) return;
        String search = searchField != null ? searchField.getText().toLowerCase().trim() : "";

        List<Event> filtered = allEvents.stream()
                .filter(e -> search.isEmpty()
                        || e.getTitre().toLowerCase().contains(search)
                        || (e.getLieu() != null && e.getLieu().toLowerCase().contains(search)))
                .filter(e -> "Tous".equals(currentFilter) || currentFilter.equals(e.getStatut()))
                .collect(Collectors.toList());

        renderCards(filtered);
    }

    private void renderCards(List<Event> events) {
        cardsContainer.getChildren().clear();
        if (countLabel != null)
            countLabel.setText(events.size() + " événement" + (events.size() > 1 ? "s" : ""));

        for (Event e : events) {
            cardsContainer.getChildren().add(buildCard(e));
        }
    }
    @FXML
    private void handleGoDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);

            // Optionnel : réappliquer le style global si tu en as un
            // scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Erreur lors du retour au dashboard : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private VBox buildCard(Event e) {
        // ── Header coloré ────────────────────────────────────
        StackPane header = new StackPane();
        header.setPrefHeight(180);

        // Gradient selon statut
        String grad = "active".equals(e.getStatut())
                ? "linear-gradient(to bottom right, #1e2a4a, #2a1e4a)"
                : "linear-gradient(to bottom right, #2a1a1a, #1a2a2a)";
        header.setStyle("-fx-background-color: " + grad + "; -fx-background-radius: 16 16 0 0;");

        Label emojiLabel = new Label("📅");
        emojiLabel.setStyle("-fx-font-size: 44px;");

        // Badge date
        VBox dateBadge = new VBox(0);
        dateBadge.setAlignment(Pos.CENTER);
        dateBadge.setStyle("-fx-background-color: rgba(123,158,240,0.15); -fx-background-radius: 10;" +
                "-fx-border-color: rgba(123,158,240,0.3); -fx-border-radius: 10; -fx-padding: 7 12;");
        String day   = e.getDateEvent() != null ? String.valueOf(e.getDateEvent().toLocalDate().getDayOfMonth()) : "—";
        String month = e.getDateEvent() != null ? e.getDateEvent().toLocalDate().getMonth().toString().substring(0,3) : "—";
        Label dayLbl = new Label(day);
        dayLbl.setStyle("-fx-font-size: 20px; -fx-font-weight: 700; -fx-text-fill: #7b9ef0; -fx-font-family: 'Georgia';");
        Label monLbl = new Label(month);
        monLbl.setStyle("-fx-font-size: 9px; -fx-text-fill: #7b9ef0; -fx-font-family: 'Courier New';");
        dateBadge.getChildren().addAll(dayLbl, monLbl);
        StackPane.setAlignment(dateBadge, Pos.TOP_LEFT);
        dateBadge.setTranslateX(14); dateBadge.setTranslateY(14);

        // Badge statut
        String sc = "active".equals(e.getStatut()) ? "rgba(76,175,125,0.2)" : "rgba(232,125,125,0.2)";
        String tc = "active".equals(e.getStatut()) ? "#4caf7d" : "#e87d7d";
        Label badgeStatut = new Label("● " + (e.getStatut() != null ? e.getStatut() : "—"));
        badgeStatut.setStyle("-fx-background-color: " + sc + "; -fx-text-fill: " + tc + ";" +
                "-fx-font-size: 10px; -fx-padding: 4 12; -fx-background-radius: 20;" +
                "-fx-border-color: " + tc + "44; -fx-border-radius: 20;");
        StackPane.setAlignment(badgeStatut, Pos.TOP_RIGHT);
        badgeStatut.setTranslateX(-14); badgeStatut.setTranslateY(14);

        header.getChildren().addAll(emojiLabel, dateBadge, badgeStatut);

        // ── Content ─────────────────────────────────────────
        VBox content = new VBox(12);
        content.setStyle("-fx-padding: 20 22 22 22;");

        Label titre = new Label(e.getTitre());
        titre.setStyle("-fx-font-size: 15px; -fx-font-weight: 700; -fx-text-fill: #e8e8f0;" +
                "-fx-font-family: 'Georgia'; -fx-wrap-text: true;");
        titre.setMaxWidth(326);

        Label desc = new Label(e.getDescription() != null && e.getDescription().length() > 75
                ? e.getDescription().substring(0, 75) + "…" : e.getDescription());
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a5f73; -fx-wrap-text: true; -fx-line-spacing: 2;");
        desc.setMaxWidth(326);

        // Lieu + Capacité
        HBox meta = new HBox(16);
        meta.setStyle("-fx-padding: 4 0 0 0;");
        Label lieu = new Label("📍 " + (e.getLieu() != null ? e.getLieu() : "—"));
        lieu.setStyle("-fx-font-size: 11px; -fx-text-fill: #8890aa;");
        Region metaSpacer = new Region(); HBox.setHgrow(metaSpacer, Priority.ALWAYS);
        Label capa = new Label("👥 " + e.getCapacite() + " places");
        capa.setStyle("-fx-font-size: 11px; -fx-text-fill: #8890aa;");
        meta.getChildren().addAll(lieu, metaSpacer, capa);

        // Dates range
        HBox dateRange = new HBox(8);
        dateRange.setAlignment(Pos.CENTER_LEFT);
        dateRange.setStyle("-fx-background-color: #1e2130; -fx-background-radius: 8; -fx-padding: 8 12;");
        Label calIcon = new Label("🗓");
        calIcon.setStyle("-fx-font-size: 11px;");
        String dateStr = (e.getDateEvent() != null ? e.getDateEvent().toString() : "—")
                + "  →  " + (e.getDateFin() != null ? e.getDateFin().toString() : "—");
        Label dateLbl = new Label(dateStr);
        dateLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #7b9ef0; -fx-font-family: 'Courier New';");
        dateRange.getChildren().addAll(calIcon, dateLbl);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #2a2d3a;");

        // Prix + CTA
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_LEFT);
        VBox prixBox = new VBox(2);
        Label prixLabel = new Label("PAR PERSONNE");
        prixLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #3d4055; -fx-font-family: 'Courier New';");
        Label prixVal = new Label(String.format("%.0f TND", e.getPrix()));
        prixVal.setStyle("-fx-font-size: 22px; -fx-font-weight: 700; -fx-text-fill: #7b9ef0; -fx-font-family: 'Georgia';");
        prixBox.getChildren().addAll(prixLabel, prixVal);
        Region footerSpacer = new Region(); HBox.setHgrow(footerSpacer, Priority.ALWAYS);
        Button btnInscrire = new Button("S'inscrire →");
        btnInscrire.setStyle("-fx-background-color: #7b9ef0; -fx-text-fill: #0d1117;" +
                "-fx-font-size: 12px; -fx-font-weight: 700; -fx-padding: 10 20;" +
                "-fx-background-radius: 10; -fx-cursor: hand;");
        footer.getChildren().addAll(prixBox, footerSpacer, btnInscrire);

        content.getChildren().addAll(titre, desc, meta, dateRange, sep, footer);

        // ── Card wrapper ─────────────────────────────────────
        VBox card = new VBox(header, content);
        card.setPrefWidth(370);
        card.setStyle("-fx-background-color: #16181f; -fx-background-radius: 16;" +
                "-fx-border-color: #2a2d3a; -fx-border-radius: 16;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 24, 0, 0, 6); -fx-cursor: hand;");
        return card;
    }

    @FXML
    private void handleGoOffres(ActionEvent event) {
        navigateTo("/front/cardoffre.fxml", event);
    }

    private void navigateTo(String path, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            ((Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow()).getScene().setRoot(root);
        } catch (IOException e) { System.err.println("Erreur nav : " + e.getMessage()); }
    }

    @FXML
    private void handleMap() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/event/mapevent.fxml")
            );
            Parent root = loader.load();
            Stage stage = (Stage) cardsContainer.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 720));
            stage.setTitle("Carte des Événements");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
