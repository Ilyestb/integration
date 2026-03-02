package controllers;

import entities.Event;
import entities.Offre;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import services.ServiceEvent;
import services.ServiceOffre;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class StatistiqueController implements Initializable {

    // ── Totaux ───────────────────────────────────────────────
    @FXML private Label totalOffresLabel;
    @FXML private Label totalEventsLabel;

    // ── Pourcentages Offres ──────────────────────────────────
    @FXML private Label offresActivePctLabel;
    @FXML private Label offresExpirePctLabel;

    // ── Pourcentages Événements ──────────────────────────────
    @FXML private Label eventsActivePctLabel;
    @FXML private Label eventsExpirePctLabel;

    // ── Graphiques ───────────────────────────────────────────
    @FXML private PieChart offresPieChart;
    @FXML private PieChart eventsPieChart;

    private final ServiceOffre serviceOffre = new ServiceOffre();
    private final ServiceEvent serviceEvent = new ServiceEvent();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadStatistiques();
    }

    private void loadStatistiques() {
        try {
            loadStatOffres();
            loadStatEvents();
        } catch (Exception e) {
            showAlert("Erreur", "Impossible de charger les statistiques : " + e.getMessage());
        }
    }

    // ────────────────────────────────────────────────────────
    //  OFFRES  (seulement Active / Expirée)
    // ────────────────────────────────────────────────────────
    private void loadStatOffres() throws Exception {
        List<Offre> offres = serviceOffre.getAllOffres();
        int total = offres.size();

        setText(totalOffresLabel, String.valueOf(total));

        if (total == 0) {
            setText(offresActivePctLabel, "0%");
            setText(offresExpirePctLabel, "0%");
            return;
        }

        Map<String, Long> byStatut = offres.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getStatut() != null ? o.getStatut().toLowerCase() : "autre",
                        Collectors.counting()));

        long active = byStatut.getOrDefault("active",  0L);
        long expire = byStatut.getOrDefault("expiree", 0L);

        double pctActive = (active * 100.0) / total;
        double pctExpire = (expire * 100.0) / total;

        setText(offresActivePctLabel, String.format("%.1f%%", pctActive));
        setText(offresExpirePctLabel, String.format("%.1f%%", pctExpire));

        // Données du graphique
        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        if (active > 0) data.add(new PieChart.Data(String.format("Actives  %.1f%%", pctActive), active));
        if (expire > 0) data.add(new PieChart.Data(String.format("Expire %.1f%%", pctExpire), expire));

        offresPieChart.setData(data);

        // Couleurs bleu clair / bleu foncé
        applyColors(offresPieChart, new String[]{"#3498db", "#1a5276"});
    }

    // ────────────────────────────────────────────────────────
    //  ÉVÉNEMENTS  (seulement Active / Expirée)
    // ────────────────────────────────────────────────────────
    private void loadStatEvents() throws Exception {
        List<Event> events = serviceEvent.getAllEvents();
        int total = events.size();

        setText(totalEventsLabel, String.valueOf(total));

        if (total == 0) {
            setText(eventsActivePctLabel, "0%");
            setText(eventsExpirePctLabel, "0%");
            return;
        }

        Map<String, Long> byStatut = events.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getStatut() != null ? e.getStatut().toLowerCase() : "autre",
                        Collectors.counting()));

        long active = byStatut.getOrDefault("active", 0L);
        long expire = byStatut.getOrDefault("expire", 0L);

        double pctActive = (active * 100.0) / total;
        double pctExpire = (expire * 100.0) / total;

        setText(eventsActivePctLabel, String.format("%.1f%%", pctActive));
        setText(eventsExpirePctLabel, String.format("%.1f%%", pctExpire));

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        if (active > 0) data.add(new PieChart.Data(String.format("Actifs  %.1f%%",  pctActive), active));
        if (expire > 0) data.add(new PieChart.Data(String.format("Expire %.1f%%", pctExpire), expire));

        eventsPieChart.setData(data);

        // Couleurs bleu clair / bleu foncé
        applyColors(eventsPieChart, new String[]{"#3498db", "#1a5276"});
    }

    // ────────────────────────────────────────────────────────
    //  Colorier les tranches
    // ────────────────────────────────────────────────────────
    private void applyColors(PieChart chart, String[] colors) {
        chart.applyCss();
        chart.layout();
        int i = 0;
        for (PieChart.Data d : chart.getData()) {
            if (d.getNode() != null && i < colors.length) {
                d.getNode().setStyle("-fx-pie-color: " + colors[i] + ";");
            }
            i++;
        }
    }

    // ────────────────────────────────────────────────────────
    //  Navigation
    // ────────────────────────────────────────────────────────
    @FXML private void handleRefresh(ActionEvent e)   { loadStatistiques(); }
    @FXML private void handleDashboard(ActionEvent e) { navigateTo("/dashboard.fxml", e); }
    @FXML private void handleOffres(ActionEvent e)    { navigateTo("/offre/listoffre.fxml", e); }
    @FXML private void handleEvents(ActionEvent e)    { navigateTo("/event/listevent.fxml", e); }

    private void navigateTo(String path, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException ex) {
            showAlert("Erreur navigation", ex.getMessage());
        }
    }

    private void setText(Label label, String value) {
        if (label != null) label.setText(value);
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle(title); a.setHeaderText(null); a.showAndWait();
    }
}