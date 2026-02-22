package controllers;

import entities.Coupon;
import entities.Offre;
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
import javafx.scene.shape.Rectangle;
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

public class OffreListController implements Initializable {

    @FXML private FlowPane offersContainer;
    @FXML private TextField searchField;
    @FXML private TextField codeField;
    @FXML private Label couponMsg;
    @FXML private Label couponBadge;
    @FXML private VBox sidebarVBox;
    @FXML private Label countLabel; // shows total offers count

    private final ServiceOffre serviceOffre = new ServiceOffre();
    private final ServiceCoupon serviceCoupon = new ServiceCoupon();

    private List<Offre> allOffres;
    private Coupon couponActif = null;

    private static final String IMAGES_DIR =
            "D:/3A14/pi_java/crud/WorkshopJdbc-3A14/src/main/resources/images/";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (searchField != null) {
            searchField.textProperty().addListener((obs, o, n) -> applySearch(n));
        }

        loadCards();
        hideCouponMsg();

        if (sidebarVBox != null) {
            sidebarVBox.setVisible(true);
            sidebarVBox.setManaged(true);
        }
    }

    // ── Load offers ─────────────────────────────
    private void loadCards() {
        try {
            allOffres = serviceOffre.getAllOffres();
            renderCards(allOffres);
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de charger les offres : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void applySearch(String query) {
        if (allOffres == null) return;
        String q = query.toLowerCase().trim();
        List<Offre> filtered = q.isEmpty() ? allOffres : allOffres.stream()
                .filter(o -> o.getTitre().toLowerCase().contains(q)
                        || (o.getDescription() != null && o.getDescription().toLowerCase().contains(q)))
                .collect(Collectors.toList());
        renderCards(filtered);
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

    private void renderCards(List<Offre> offres) {
        offersContainer.getChildren().clear();

        if (offres != null) {
            for (Offre o : offres) {
                offersContainer.getChildren().add(buildCard(o));
            }
        }

        if (countLabel != null) {
            countLabel.setText((offres != null ? offres.size() : 0) + " offres");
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
        VBox card = new VBox(0);
        card.setPrefWidth(380);
        card.setStyle(
                "-fx-background-color: white; -fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 16, 0, 0, 3);" +
                        "-fx-cursor: hand;");

        StackPane imgZone = new StackPane();
        imgZone.setPrefHeight(200);
        imgZone.setStyle("-fx-background-color: #cfd8dc;");
        Rectangle clip = new Rectangle(380, 200);
        clip.setArcWidth(24);
        clip.setArcHeight(24);
        imgZone.setClip(clip);

        ImageView iv = loadImage(o.getImage(), 380, 200);
        if (iv != null) imgZone.getChildren().add(iv);
        else imgZone.getChildren().add(new Label(emojiType(o.getTypeOffre())));

        if (couponActif != null) {
            Label badge = new Label("−" + (int) couponActif.getPourcentage() + "%");
            badge.setStyle("-fx-background-color: #e53935; -fx-text-fill: white;" +
                    "-fx-font-size:14px; -fx-font-weight:700; -fx-padding:6 12;" +
                    "-fx-background-radius:0 0 10 0;");
            StackPane.setAlignment(badge, Pos.TOP_LEFT);
            imgZone.getChildren().add(badge);
        }

        VBox body = new VBox(10);
        body.setStyle("-fx-padding: 16 18 18 18;");

        Label titre = new Label(o.getTitre());
        titre.setStyle("-fx-font-size: 18px; -fx-font-weight: 700; -fx-text-fill: #1a2035;");

        Label descLbl = new Label(o.getDescription() != null
                ? (o.getDescription().length() > 70 ? o.getDescription().substring(0, 70) + "…" : o.getDescription())
                : "");
        descLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #78909c;");

        body.getChildren().addAll(titre, descLbl);
        card.getChildren().addAll(imgZone, body);

        return card;
    }

    // ── Helpers ──────────────────────────────────────────────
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
            ImageView iv = new ImageView(img); iv.setFitWidth(w); iv.setFitHeight(h); iv.setPreserveRatio(false);
            return iv;
        } catch (Exception e) { return null; }
    }

    private String emojiType(String t) {
        if (t == null) return "🌍";
        return switch (t) {
            case "voyage" -> "🏖"; case "vol" -> "✈"; case "hebergement" -> "🏨";
            case "circuit" -> "🗺"; case "croisiere" -> "🚢"; case "excursion" -> "🏔";
            default -> "🌍";
        };
    }

    private void showAlert(String title, String msg, Alert.AlertType alertType) {
        Alert a = new Alert(alertType, msg, ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    // ── Navigation / Sidebar corrigée ───────────────────────────
    private void navigateTo(String fxmlPath, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException ex) {
            showAlert("Erreur navigation", "Impossible de charger : " + fxmlPath + "\n" + ex.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML private void handleDashboard(ActionEvent e) { navigateTo("/dashboard.fxml", e); }
    @FXML private void handleOffres(ActionEvent e) { navigateTo("/offre/listoffre.fxml", e); }
    @FXML private void handleEvents(ActionEvent e) { navigateTo("/event/listevent.fxml", e); }
    @FXML private void handleReservations(ActionEvent e) { navigateTo("/reservation/listreservation.fxml", e); }
    @FXML private void handleDeconnexion(ActionEvent e) { navigateTo("/login.fxml", e); }
    @FXML private void handleGuides(ActionEvent e) { navigateTo("/guide/listguide.fxml", e); }
    @FXML private void handleCataloguePDF(ActionEvent e) { navigateTo("/pdf/catalogue.fxml", e); }
    @FXML private void handleGuidesPDF(ActionEvent e) { navigateTo("/pdf/guides.fxml", e); }
    @FXML private void handleFrontOffres(ActionEvent e) { navigateTo("/front/offres.fxml", e); }
    @FXML private void handleFrontEvents(ActionEvent e) { navigateTo("/front/events.fxml", e); }

    @FXML private void handleAdd(ActionEvent e) { navigateTo("/offre/addoffre.fxml", e); }
}