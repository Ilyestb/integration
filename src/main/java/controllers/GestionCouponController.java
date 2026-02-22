package controllers;

import entities.Coupon;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import services.ServiceCoupon;

import java.net.URL;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class GestionCouponController implements Initializable {

    @FXML private TextField        codeField;
    @FXML private TextArea         descriptionField;
    @FXML private TextField        pourcentageField;
    @FXML private DatePicker       dateDebutPicker;
    @FXML private DatePicker       dateFinPicker;
    @FXML private TextField        maxUtilField;
    @FXML private ComboBox<String> statutField;
    @FXML private Label            msgLabel;
    @FXML private FlowPane         couponsContainer;

    private final ServiceCoupon service = new ServiceCoupon();
    private Coupon couponSelectionne = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        statutField.setItems(FXCollections.observableArrayList("active", "inactive", "expire"));
        statutField.setValue("active");
        chargerCoupons();
    }

    // ── Afficher les cards ─────────────────────────────────────
    @FXML
    public void chargerCoupons() {
        try {
            couponsContainer.getChildren().clear();
            List<Coupon> coupons = service.getAll();
            for (Coupon c : coupons) {
                couponsContainer.getChildren().add(buildCard(c));
            }
        } catch (SQLException e) { showErr(e.getMessage()); }
    }

    // ── Ajouter ───────────────────────────────────────────────
    @FXML
    private void ajouterCoupon(ActionEvent e) {
        if (!valider()) return;
        try {
            service.ajouter(fromForm());
            showOk("Coupon \"" + codeField.getText().toUpperCase().trim() + "\" créé !");
            clearForm();
            chargerCoupons();
        } catch (SQLException ex) { showErr("Erreur BDD : " + ex.getMessage()); }
    }

    // ── Modifier ──────────────────────────────────────────────
    @FXML
    private void modifierCoupon(ActionEvent e) {
        if (couponSelectionne == null) { showErr("Cliquez sur un coupon."); return; }
        if (!valider()) return;
        try {
            Coupon c = fromForm();
            c.setIdCoupon(couponSelectionne.getIdCoupon());
            c.setNbUtilisation(couponSelectionne.getNbUtilisation());
            service.modifier(c);
            showOk("Coupon modifié !");
            clearForm();
            chargerCoupons();
        } catch (SQLException ex) { showErr("Erreur BDD : " + ex.getMessage()); }
    }

    // ── Supprimer ─────────────────────────────────────────────
    @FXML
    private void supprimerCoupon(ActionEvent e) {
        if (couponSelectionne == null) { showErr("Cliquez sur un coupon."); return; }
        Alert dlg = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le coupon \"" + couponSelectionne.getCode() + "\" ?",
                ButtonType.OK, ButtonType.CANCEL);
        dlg.setHeaderText("Confirmation");
        dlg.showAndWait().filter(r -> r == ButtonType.OK).ifPresent(r -> {
            try {
                service.supprimer(couponSelectionne.getIdCoupon());
                showOk("Supprimé.");
                clearForm();
                chargerCoupons();
            } catch (SQLException ex) { showErr(ex.getMessage()); }
        });
    }

    // ── Effacer ───────────────────────────────────────────────
    @FXML
    private void clearForm() {
        codeField.clear(); descriptionField.clear();
        pourcentageField.clear(); maxUtilField.clear();
        dateDebutPicker.setValue(null); dateFinPicker.setValue(null);
        statutField.setValue("active");
        couponSelectionne = null;
        hideMsg();
    }

    // ── Construire card ───────────────────────────────────────
    private VBox buildCard(Coupon c) {
        VBox card = new VBox(8);
        card.setPrefWidth(260);
        card.setPadding(new Insets(16));
        card.setStyle(
                "-fx-background-color: white; -fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.10),14,0,0,3);" +
                        "-fx-cursor: hand;");

        card.setOnMouseClicked(ev -> selectionner(c));

        Label lblCode = new Label("🎟 " + c.getCode());
        lblCode.setStyle("-fx-font-weight:700; -fx-font-size:14px;");

        Label lblPct = new Label("−" + (int) c.getPourcentage() + "%");
        lblPct.setStyle("-fx-font-weight:700; -fx-font-size:34px; -fx-text-fill:#1565c0;");

        String dateDeb = c.getDateDebut() != null ? c.getDateDebut().toString() : "";
        String dateFin = c.getDateFin() != null ? c.getDateFin().toString() : "";
        Label lblDates = new Label("📅 " + dateDeb + " → " + dateFin);

        card.getChildren().addAll(lblCode, lblPct, lblDates);
        return card;
    }

    // ── Pré-remplir formulaire au clic ────────────────────────
    private void selectionner(Coupon c) {
        couponSelectionne = c;

        codeField.setText(c.getCode());
        descriptionField.setText(c.getDescription() != null ? c.getDescription() : "");
        pourcentageField.setText(String.valueOf((int) c.getPourcentage()));
        maxUtilField.setText(String.valueOf(c.getMaxUtilisation()));
        statutField.setValue(c.getStatut());

        // ✅ Conversion simple pour DatePicker
        dateDebutPicker.setValue(c.getDateDebut());
        dateFinPicker.setValue(c.getDateFin());

        hideMsg();
    }

    private Coupon fromForm() {
        Coupon c = new Coupon();
        c.setCode(codeField.getText().toUpperCase().trim());
        c.setDescription(descriptionField.getText().trim());
        c.setPourcentage(Double.parseDouble(pourcentageField.getText().trim()));
        c.setMaxUtilisation(Integer.parseInt(maxUtilField.getText().trim()));
        c.setStatut(statutField.getValue());
        c.setDateDebut(dateDebutPicker.getValue());
        c.setDateFin(dateFinPicker.getValue());
        return c;
    }

    private boolean valider() {
        hideMsg();
        if (codeField.getText().isBlank()) { showErr("Code obligatoire."); return false; }
        if (pourcentageField.getText().isBlank()) { showErr("Pourcentage obligatoire."); return false; }
        if (maxUtilField.getText().isBlank()) { showErr("Limite obligatoire."); return false; }
        if (dateDebutPicker.getValue() == null) { showErr("Date début obligatoire."); return false; }
        if (dateFinPicker.getValue() == null) { showErr("Date fin obligatoire."); return false; }
        if (!dateFinPicker.getValue().isAfter(dateDebutPicker.getValue())) { showErr("Date fin doit être après date début."); return false; }
        return true;
    }

    private void showErr(String m) {
        msgLabel.setText("⚠ " + m); msgLabel.setStyle("-fx-text-fill:#c62828;");
        msgLabel.setVisible(true); msgLabel.setManaged(true);
    }

    private void showOk(String m) {
        msgLabel.setText("✓ " + m); msgLabel.setStyle("-fx-text-fill:#2e7d32;");
        msgLabel.setVisible(true); msgLabel.setManaged(true);
    }

    private void hideMsg() {
        msgLabel.setVisible(false); msgLabel.setManaged(false);
    }
}
