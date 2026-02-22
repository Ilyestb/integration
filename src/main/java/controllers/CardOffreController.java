package controllers;

import entities.Coupon;
import entities.Offre;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import services.ServiceCoupon;
import services.ServiceOffre;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CardOffreController implements Initializable {

    @FXML private FlowPane cardsContainer;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterType;
    @FXML private ComboBox<String> filterStatut;
    @FXML private ComboBox<String> sortField;
    @FXML private TextField codeField;
    @FXML private Label couponMsg;
    @FXML private Label couponBadge;
    @FXML private Label countLabel;

    private final ServiceOffre serviceOffre = new ServiceOffre();
    private final ServiceCoupon serviceCoupon = new ServiceCoupon();

    private List<Offre> allOffres;
    private Coupon couponActif = null;

    private static final String IMAGES_DIR =
            "D:/3A14/pi_java/crud/WorkshopJdbc-3A14/src/main/resources/images/";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Remplir les filtres
        if (filterType != null)
            filterType.setItems(FXCollections.observableArrayList(
                    "Tous", "voyage", "excursion", "vol", "hebergement", "circuit", "croisiere"));
        if (filterStatut != null)
            filterStatut.setItems(FXCollections.observableArrayList(
                    "Tous", "active", "inactive", "expire", "complet"));
        if (sortField != null)
            sortField.setItems(FXCollections.observableArrayList(
                    "Prix ↑", "Prix ↓", "Titre A-Z"));

        // Recherche dynamique
        if (searchField != null)
            searchField.textProperty().addListener((obs, o, n) -> applyFilter());

        loadCards();
        hideCouponMsg();
    }

    private void loadCards() {
        try {
            allOffres = serviceOffre.getAllOffres();
            renderCards(allOffres);
        } catch (SQLException e) {
            System.err.println("Erreur chargement offres : " + e.getMessage());
        }
    }

    @FXML
    private void handleFilter(ActionEvent event) { applyFilter(); }

    private void applyFilter() {
        if (allOffres == null) return;

        String search = searchField != null ? searchField.getText().toLowerCase().trim() : "";
        String type   = filterType != null && filterType.getValue() != null ? filterType.getValue() : "Tous";
        String statut = filterStatut != null && filterStatut.getValue() != null ? filterStatut.getValue() : "Tous";

        List<Offre> filtered = allOffres.stream()
                .filter(o -> search.isEmpty() || o.getTitre().toLowerCase().contains(search))
                .filter(o -> "Tous".equals(type)   || type.equals(o.getTypeOffre()))
                .filter(o -> "Tous".equals(statut) || statut.equals(o.getStatut()))
                .collect(Collectors.toList());

        if (sortField != null && sortField.getValue() != null) {
            switch (sortField.getValue()) {
                case "Prix ↑" -> filtered.sort((a, b) -> Double.compare(a.getPrix(), b.getPrix()));
                case "Prix ↓" -> filtered.sort((a, b) -> Double.compare(b.getPrix(), a.getPrix()));
                case "Titre A-Z" -> filtered.sort((a, b) -> a.getTitre().compareToIgnoreCase(b.getTitre()));
            }
        }

        renderCards(filtered);
    }

    private void renderCards(List<Offre> offres) {
        cardsContainer.getChildren().clear();
        if (countLabel != null)
            countLabel.setText(offres.size() + " offre" + (offres.size() > 1 ? "s" : "") + " disponible" + (offres.size() > 1 ? "s" : ""));

        for (Offre o : offres) {
            cardsContainer.getChildren().add(buildCard(o));
        }

        if (couponBadge != null) {
            if (couponActif != null) {
                couponBadge.setText("🏷  Coupon actif : −" + (int) couponActif.getPourcentage() + "%");
                couponBadge.setStyle(
                        "-fx-background-color: rgba(46,125,50,0.12); -fx-text-fill: #2e7d32;" +
                                "-fx-font-weight:700; -fx-padding:5 14; -fx-background-radius:20;");
                couponBadge.setVisible(true);
                couponBadge.setManaged(true);
            } else {
                couponBadge.setVisible(false);
                couponBadge.setManaged(false);
            }
        }
    }

    private VBox buildCard(Offre o) {
        // ── Image / header ──────────────────────────────────
        StackPane header = new StackPane();
        header.setPrefHeight(190);
        header.setStyle("-fx-background-color: #2a2d3a; -fx-background-radius: 16 16 0 0;");

        // Emoji selon le type
        String emoji = switch (o.getTypeOffre() != null ? o.getTypeOffre() : "") {
            case "voyage"      -> "🏖";
            case "vol"         -> "✈";
            case "hebergement" -> "🏨";
            case "circuit"     -> "🗺";
            case "croisiere"   -> "🚢";
            case "excursion"   -> "🏔";
            default            -> "🌍";
        };

        Label emojiLabel = new Label(emoji);
        emojiLabel.setStyle("-fx-font-size: 52px;");

        // Badge type
        Label badgeType = new Label(o.getTypeOffre() != null ? o.getTypeOffre() : "—");
        badgeType.setStyle("-fx-background-color: rgba(201,169,110,0.92); -fx-text-fill: #1a1a2e;" +
                "-fx-font-size: 10px; -fx-font-weight: 700; -fx-padding: 4 12; -fx-background-radius: 20;");
        StackPane.setAlignment(badgeType, Pos.TOP_LEFT);
        badgeType.setTranslateX(14); badgeType.setTranslateY(14);

        // Badge statut
        String statutColor = "active".equals(o.getStatut()) ? "rgba(76,175,125,0.9)"
                : "expire".equals(o.getStatut()) ? "rgba(232,125,125,0.9)" : "rgba(100,100,120,0.9)";
        Label badgeStatut = new Label("● " + (o.getStatut() != null ? o.getStatut() : "—"));
        badgeStatut.setStyle("-fx-background-color: " + statutColor + "; -fx-text-fill: white;" +
                "-fx-font-size: 10px; -fx-padding: 4 10; -fx-background-radius: 20;");
        StackPane.setAlignment(badgeStatut, Pos.TOP_RIGHT);
        badgeStatut.setTranslateX(-14); badgeStatut.setTranslateY(14);

        // Image offre
        ImageView imgView = loadImage(o.getImage(), 340, 190);
        if (imgView != null) header.getChildren().add(imgView);

        header.getChildren().addAll(emojiLabel, badgeType, badgeStatut);

        // Ajouter badge coupon sur l'image
        if (couponActif != null) {
            Label couponBadgeImg = new Label("−" + (int) couponActif.getPourcentage() + "%");
            couponBadgeImg.setStyle("-fx-background-color: #e53935; -fx-text-fill: white;" +
                    "-fx-font-size:14px; -fx-font-weight:700; -fx-padding:6 12;" +
                    "-fx-background-radius:0 0 10 0;");
            StackPane.setAlignment(couponBadgeImg, Pos.TOP_LEFT);
            couponBadgeImg.setTranslateY(0);
            couponBadgeImg.setTranslateX(0);
            header.getChildren().add(couponBadgeImg);
        }

        // ── Content ─────────────────────────────────────────
        VBox content = new VBox(10);
        content.setStyle("-fx-padding: 20 22 22 22;");

        Label titre = new Label(o.getTitre());
        titre.setStyle("-fx-font-size: 16px; -fx-font-weight: 700; -fx-text-fill: #1a1a2e;" +
                "-fx-font-family: 'Georgia'; -fx-wrap-text: true;");
        titre.setMaxWidth(296);

        Label desc = new Label(o.getDescription() != null && o.getDescription().length() > 80
                ? o.getDescription().substring(0, 80) + "…" : o.getDescription());
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #7a7065; -fx-wrap-text: true; -fx-line-spacing: 2;");
        desc.setMaxWidth(296);

        HBox infos = new HBox(16);
        VBox vDebut = infoBox("DÉBUT", o.getDateDebut() != null ? o.getDateDebut().toString() : "—");
        VBox vFin   = infoBox("FIN",   o.getDateFin()   != null ? o.getDateFin().toString()   : "—");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox vPlaces = infoBox("PLACES", o.getPlacesDisponibles() + " restantes");
        infos.getChildren().addAll(vDebut, vFin, spacer, vPlaces);
        infos.setStyle("-fx-padding: 4 0 0 0;");

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #f0ece5;");

        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_LEFT);
        VBox prixBox = new VBox(2);
        Label prixLabel  = new Label("À PARTIR DE");
        prixLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #b0a090; -fx-font-family: 'Courier New';");

        double prixFinal = o.getPrix();
        if (couponActif != null) prixFinal = prixFinal * (100 - couponActif.getPourcentage()) / 100.0;

        Label prixVal = new Label(String.format("%.0f TND", prixFinal));
        prixVal.setStyle("-fx-font-size: 22px; -fx-font-weight: 700; -fx-text-fill: #c9622a; -fx-font-family: 'Georgia';");
        prixBox.getChildren().addAll(prixLabel, prixVal);

        Region footerSpacer = new Region(); HBox.setHgrow(footerSpacer, Priority.ALWAYS);
        Button btnReserver = new Button("Réserver →");
        btnReserver.setStyle("-fx-background-color: #1a1a2e; -fx-text-fill: #e8d5b7;" +
                "-fx-font-size: 12px; -fx-font-weight: 700; -fx-padding: 10 20;" +
                "-fx-background-radius: 10; -fx-cursor: hand;");

        footer.getChildren().addAll(prixBox, footerSpacer, btnReserver);
        content.getChildren().addAll(titre, desc, infos, sep, footer);

        VBox card = new VBox(header, content);
        card.setPrefWidth(340);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 20, 0, 4, 4); -fx-cursor: hand;");

        return card;
    }

    private VBox infoBox(String label, String value) {
        VBox box = new VBox(2);
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 9px; -fx-text-fill: #b0a090; -fx-font-family: 'Courier New';");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 11px; -fx-text-fill: #4a4035;");
        box.getChildren().addAll(l, v);
        return box;
    }

    private ImageView loadImage(String path, double w, double h) {
        if (path == null || path.isBlank()) return null;
        String url = null;
        if (path.startsWith("http://") || path.startsWith("https://")) url = path;
        if (url == null) { File f = new File(path); if (f.isAbsolute() && f.exists()) url = f.toURI().toString(); }
        if (url == null) { File f = new File(IMAGES_DIR + path); if (f.exists()) url = f.toURI().toString(); }
        if (url == null) { URL r = getClass().getResource("/images/" + path); if (r != null) url = r.toExternalForm(); }
        if (url == null) return null;
        try {
            Image img = new Image(url, w, h, false, true, true);
            if (img.isError()) return null;
            ImageView iv = new ImageView(img);
            iv.setFitWidth(w);
            iv.setFitHeight(h);
            iv.setPreserveRatio(false);
            return iv;
        } catch (Exception e) { return null; }
    }

    // ── Coupon logic ─────────────────────────────
    @FXML
    private void appliquerCoupon(ActionEvent e) {
        try {
            String[] msg = {""};
            Coupon c = serviceCoupon.validerCode(codeField.getText(), msg);

            if (c != null) {
                couponActif = c;
                showCouponOk("✅  " + msg[0]);
            } else {
                couponActif = null;
                showCouponErr(msg[0]);
            }

            renderCards(allOffres);

        } catch (SQLException ex) {
            showCouponErr("Erreur serveur : " + ex.getMessage());
        }
    }

    @FXML
    private void annulerCoupon(ActionEvent e) {
        couponActif = null;
        codeField.clear();
        hideCouponMsg();
        renderCards(allOffres);
    }

    private void showCouponOk(String msg) {
        if (couponMsg == null) return;
        couponMsg.setText(msg);
        couponMsg.setStyle("-fx-text-fill:#2e7d32; -fx-font-weight:700; -fx-font-size:13px;");
        couponMsg.setVisible(true);
        couponMsg.setManaged(true);
    }

    private void showCouponErr(String msg) {
        if (couponMsg == null) return;
        couponMsg.setText(msg);
        couponMsg.setStyle("-fx-text-fill:#c62828; -fx-font-weight:700; -fx-font-size:13px;");
        couponMsg.setVisible(true);
        couponMsg.setManaged(true);
    }

    private void hideCouponMsg() {
        if (couponMsg == null) return;
        couponMsg.setVisible(false);
        couponMsg.setManaged(false);
    }

    // ── Navigation ─────────────────────────────
    @FXML
    public void handleGoEvents(ActionEvent event) {
        navigateTo("/front/cardevent.fxml", event);
    }

    private void navigateTo(String path, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            ((Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow()).getScene().setRoot(root);
        } catch (IOException e) { System.err.println("Erreur nav : " + e.getMessage()); }
    }
    @FXML
    private void handleGoDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/dashboard.fxml"));
            Parent root = loader.load();
            ((Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow()).getScene().setRoot(root);
        } catch (IOException e) {
            System.err.println("Erreur navigation vers Dashboard : " + e.getMessage());
        }
    }
}