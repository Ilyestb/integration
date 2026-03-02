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

    private static final String STATUT_ACTIVE  = "active";
    private static final String STATUT_EXPIREE = "expiree";

    private static final String IMAGES_DIR =
            "D:/3A14/pi_java/crud/WorkshopJdbc-3A14/src/main/resources/images/";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (filterType != null)
            filterType.setItems(FXCollections.observableArrayList("Tous", "voyage", "excursion", "vol"));
        if (filterStatut != null)
            filterStatut.setItems(FXCollections.observableArrayList("Tous", STATUT_ACTIVE, STATUT_EXPIREE));
        if (sortField != null)
            sortField.setItems(FXCollections.observableArrayList("Prix ↑", "Prix ↓", "Titre A-Z"));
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

    @FXML private void handleFilter(ActionEvent event) { applyFilter(); }

    private void applyFilter() {
        if (allOffres == null) return;
        String search = searchField  != null ? searchField.getText().toLowerCase().trim() : "";
        String type   = filterType   != null && filterType.getValue()   != null ? filterType.getValue()   : "Tous";
        String statut = filterStatut != null && filterStatut.getValue() != null ? filterStatut.getValue() : "Tous";

        List<Offre> filtered = allOffres.stream()
                .filter(o -> search.isEmpty() || o.getTitre().toLowerCase().contains(search))
                .filter(o -> "Tous".equals(type)   || type.equals(o.getTypeOffre()))
                .filter(o -> "Tous".equals(statut) || statut.equals(o.getStatut()))
                .collect(Collectors.toList());

        if (sortField != null && sortField.getValue() != null) {
            switch (sortField.getValue()) {
                case "Prix ↑"    -> filtered.sort((a, b) -> Double.compare(a.getPrix(), b.getPrix()));
                case "Prix ↓"    -> filtered.sort((a, b) -> Double.compare(b.getPrix(), a.getPrix()));
                case "Titre A-Z" -> filtered.sort((a, b) -> a.getTitre().compareToIgnoreCase(b.getTitre()));
            }
        }
        renderCards(filtered);
    }

    private void renderCards(List<Offre> offres) {
        cardsContainer.getChildren().clear();
        if (countLabel != null)
            countLabel.setText(offres.size() + " offre" + (offres.size() > 1 ? "s" : "")
                    + " disponible" + (offres.size() > 1 ? "s" : ""));
        for (Offre o : offres)
            cardsContainer.getChildren().add(buildCard(o));

        if (couponBadge != null) {
            if (couponActif != null) {
                couponBadge.setText("🏷  Coupon actif : −" + (int) couponActif.getPourcentage() + "%");
                couponBadge.setStyle(
                        "-fx-background-color: #dcfce7; -fx-text-fill: #16a34a;" +
                                "-fx-font-weight:700; -fx-padding:5 14; -fx-background-radius:20;");
                couponBadge.setVisible(true); couponBadge.setManaged(true);
            } else {
                couponBadge.setVisible(false); couponBadge.setManaged(false);
            }
        }
    }

    private VBox buildCard(Offre o) {
        // ── Image / header ──────────────────────────────────
        StackPane header = new StackPane();
        header.setPrefHeight(190);

        String emoji = switch (o.getTypeOffre() != null ? o.getTypeOffre() : "") {
            case "voyage"      -> "🏖";
            case "vol"         -> "✈";
            case "hebergement" -> "🏨";
            case "circuit"     -> "🗺";
            case "croisiere"   -> "🚢";
            case "excursion"   -> "🏔";
            default            -> "🌍";
        };

        // Gradient selon type
        String grad = switch (o.getTypeOffre() != null ? o.getTypeOffre() : "") {
            case "voyage"   -> "linear-gradient(to bottom right, #3b82f6, #8b5cf6)";
            case "vol"      -> "linear-gradient(to bottom right, #0ea5e9, #3b82f6)";
            case "excursion"-> "linear-gradient(to bottom right, #16a34a, #0ea5e9)";
            default         -> "linear-gradient(to bottom right, #f59e0b, #ef4444)";
        };
        header.setStyle("-fx-background-color: " + grad + "; -fx-background-radius: 16 16 0 0;");

        Label emojiLabel = new Label(emoji);
        emojiLabel.setStyle("-fx-font-size: 52px;");

        Label badgeType = new Label(o.getTypeOffre() != null ? o.getTypeOffre() : "—");
        badgeType.setStyle(
                "-fx-background-color: rgba(255,255,255,0.9); -fx-text-fill: #1e293b;" +
                        "-fx-font-size: 10px; -fx-font-weight: 700; -fx-padding: 4 12; -fx-background-radius: 20;");
        StackPane.setAlignment(badgeType, Pos.TOP_LEFT);
        badgeType.setTranslateX(14); badgeType.setTranslateY(14);

        // Badge statut
        boolean isActive  = STATUT_ACTIVE.equals(o.getStatut());
        boolean isExpired = STATUT_EXPIREE.equals(o.getStatut());
        String badgeBg  = isActive ? "#dcfce7" : isExpired ? "#fee2e2" : "#f1f5f9";
        String badgeTxt = isActive ? "#16a34a" : isExpired ? "#dc2626" : "#64748b";
        Label badgeStatut = new Label("● " + (o.getStatut() != null ? o.getStatut() : "—"));
        badgeStatut.setStyle(
                "-fx-background-color: " + badgeBg + "; -fx-text-fill: " + badgeTxt + ";" +
                        "-fx-font-size: 10px; -fx-padding: 4 10; -fx-background-radius: 20; -fx-font-weight: 700;");
        StackPane.setAlignment(badgeStatut, Pos.TOP_RIGHT);
        badgeStatut.setTranslateX(-14); badgeStatut.setTranslateY(14);

        ImageView imgView = loadImage(o.getImage(), 340, 190);
        if (imgView != null) header.getChildren().add(imgView);
        header.getChildren().addAll(emojiLabel, badgeType, badgeStatut);

        // Badge coupon sur la card
        if (couponActif != null) {
            Label couponBadgeImg = new Label("−" + (int) couponActif.getPourcentage() + "%");
            couponBadgeImg.setStyle(
                    "-fx-background-color: #ef4444; -fx-text-fill: white;" +
                            "-fx-font-size:14px; -fx-font-weight:700; -fx-padding:6 12;" +
                            "-fx-background-radius:0 0 10 0;");
            StackPane.setAlignment(couponBadgeImg, Pos.TOP_LEFT);
            header.getChildren().add(couponBadgeImg);
        }

        // ── Content ─────────────────────────────────────────
        VBox content = new VBox(10);
        content.setStyle("-fx-padding: 20 22 22 22; -fx-background-color: white;");

        Label titre = new Label(o.getTitre());
        titre.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: 700; -fx-text-fill: #0f172a;" +
                        "-fx-font-family: 'Georgia'; -fx-wrap-text: true;");
        titre.setMaxWidth(296);

        String descTxt = o.getDescription() != null && o.getDescription().length() > 80
                ? o.getDescription().substring(0, 80) + "…" : o.getDescription();
        Label desc = new Label(descTxt);
        desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-wrap-text: true; -fx-line-spacing: 2;");
        desc.setMaxWidth(296);

        HBox infos = new HBox(16);
        VBox vDebut  = infoBox("DÉBUT",  o.getDateDebut() != null ? o.getDateDebut().toString() : "—");
        VBox vFin    = infoBox("FIN",    o.getDateFin()   != null ? o.getDateFin().toString()   : "—");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox vPlaces = infoBox("PLACES", o.getPlacesDisponibles() + " restantes");
        infos.getChildren().addAll(vDebut, vFin, spacer, vPlaces);
        infos.setStyle("-fx-padding: 4 0 0 0;");

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #e2e8f0;");

        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_LEFT);
        VBox prixBox = new VBox(2);
        Label prixLabel = new Label("À PARTIR DE");
        prixLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #94a3b8; -fx-font-family: 'Courier New';");

        double prixFinal = o.getPrix();
        if (couponActif != null) prixFinal = prixFinal * (100 - couponActif.getPourcentage()) / 100.0;

        Label prixVal = new Label(String.format("%.0f TND", prixFinal));
        prixVal.setStyle("-fx-font-size: 22px; -fx-font-weight: 700; -fx-text-fill: #0f172a; -fx-font-family: 'Georgia';");

        // Prix barré si coupon actif
        if (couponActif != null) {
            Label prixOriginal = new Label(String.format("%.0f TND", o.getPrix()));
            prixOriginal.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8; -fx-strikethrough: true;");
            prixBox.getChildren().addAll(prixLabel, prixVal, prixOriginal);
        } else {
            prixBox.getChildren().addAll(prixLabel, prixVal);
        }

        Region footerSpacer = new Region(); HBox.setHgrow(footerSpacer, Priority.ALWAYS);
        Button btnReserver = new Button("Réserver →");
        btnReserver.setStyle(
                "-fx-background-color: #3b82f6; -fx-text-fill: white;" +
                        "-fx-font-size: 12px; -fx-font-weight: 700; -fx-padding: 10 20;" +
                        "-fx-background-radius: 10; -fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(59,130,246,0.3), 10, 0, 0, 0);");

        footer.getChildren().addAll(prixBox, footerSpacer, btnReserver);
        content.getChildren().addAll(titre, desc, infos, sep, footer);

        VBox card = new VBox(header, content);
        card.setPrefWidth(340);
        card.setStyle(
                "-fx-background-color: white; -fx-background-radius: 16;" +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 16;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 18, 0, 0, 5); -fx-cursor: hand;");
        return card;
    }

    private VBox infoBox(String label, String value) {
        VBox box = new VBox(2);
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 9px; -fx-text-fill: #94a3b8; -fx-font-family: 'Courier New';");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 11px; -fx-text-fill: #334155;");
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
            iv.setFitWidth(w); iv.setFitHeight(h); iv.setPreserveRatio(false);
            return iv;
        } catch (Exception e) { return null; }
    }

    // ── Coupon ─────────────────────────────────────────────
    @FXML
    private void appliquerCoupon(ActionEvent e) {
        try {
            String[] msg = {""};
            Coupon c = serviceCoupon.validerCode(codeField.getText(), msg);
            if (c != null) { couponActif = c; showCouponOk("✅  " + msg[0]); }
            else           { couponActif = null; showCouponErr(msg[0]); }
            renderCards(allOffres);
        } catch (SQLException ex) { showCouponErr("Erreur serveur : " + ex.getMessage()); }
    }

    @FXML
    private void annulerCoupon(ActionEvent e) {
        couponActif = null; codeField.clear(); hideCouponMsg(); renderCards(allOffres);
    }

    private void showCouponOk(String msg) {
        if (couponMsg == null) return;
        couponMsg.setText(msg);
        couponMsg.setStyle("-fx-text-fill:#16a34a; -fx-font-weight:700; -fx-font-size:13px;");
        couponMsg.setVisible(true); couponMsg.setManaged(true);
    }

    private void showCouponErr(String msg) {
        if (couponMsg == null) return;
        couponMsg.setText(msg);
        couponMsg.setStyle("-fx-text-fill:#dc2626; -fx-font-weight:700; -fx-font-size:13px;");
        couponMsg.setVisible(true); couponMsg.setManaged(true);
    }

    private void hideCouponMsg() {
        if (couponMsg == null) return;
        couponMsg.setVisible(false); couponMsg.setManaged(false);
    }

    // ── Navigation ─────────────────────────────────────────
    @FXML public void handleGoEvents(ActionEvent event)    { navigateTo("/front/cardevent.fxml", event); }
    @FXML private void handleGoDashboard(ActionEvent event){ navigateTo("/dashboard.fxml", event); }

    private void navigateTo(String path, ActionEvent event) {
        try {
            URL location = getClass().getResource(path);
            if (location == null) {
                String stripped = path.startsWith("/") ? path.substring(1) : path;
                location = Thread.currentThread().getContextClassLoader().getResource(stripped);
            }
            if (location == null) { System.err.println("FXML introuvable : " + path); return; }
            FXMLLoader loader = new FXMLLoader(location);
            Parent root = loader.load();
            ((Stage)((javafx.scene.Node)event.getSource()).getScene().getWindow()).getScene().setRoot(root);
        } catch (IOException e) { System.err.println("Erreur nav : " + e.getMessage()); }
    }
}
