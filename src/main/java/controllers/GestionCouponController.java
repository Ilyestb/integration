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
import java.sql.SQLException;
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

    @FXML
    public void chargerCoupons() {
        try {
            couponsContainer.getChildren().clear();
            List<Coupon> coupons = service.getAll();
            for (Coupon c : coupons)
                couponsContainer.getChildren().add(buildCard(c));
        } catch (SQLException e) { showErr(e.getMessage()); }
    }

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

    @FXML
    private void clearForm() {
        codeField.clear(); descriptionField.clear();
        pourcentageField.clear(); maxUtilField.clear();
        dateDebutPicker.setValue(null); dateFinPicker.setValue(null);
        statutField.setValue("active");
        couponSelectionne = null;
        hideMsg();
    }

    // ── buildCard — thème clair ────────────────────────────
    private VBox buildCard(Coupon c) {
        VBox card = new VBox(10);
        card.setPrefWidth(260);
        card.setPadding(new Insets(18));
        card.setStyle(
                "-fx-background-color: white; -fx-background-radius: 14;" +
                        "-fx-border-color: #e2e8f0; -fx-border-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 14, 0, 0, 4);" +
                        "-fx-cursor: hand;");
        card.setOnMouseClicked(ev -> selectionner(c));

        // Hover effect — sélection
        card.setOnMouseEntered(ev -> card.setStyle(
                "-fx-background-color: white; -fx-background-radius: 14;" +
                        "-fx-border-color: #3b82f6; -fx-border-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(59,130,246,0.18), 14, 0, 0, 4);" +
                        "-fx-cursor: hand;"));
        card.setOnMouseExited(ev -> {
            boolean selected = couponSelectionne != null
                    && couponSelectionne.getIdCoupon() == c.getIdCoupon();
            if (selected) return; // garde le style sélection
            card.setStyle(
                    "-fx-background-color: white; -fx-background-radius: 14;" +
                            "-fx-border-color: #e2e8f0; -fx-border-radius: 14;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 14, 0, 0, 4);" +
                            "-fx-cursor: hand;");
        });

        // Code
        HBox codeRow = new HBox(8);
        codeRow.setAlignment(Pos.CENTER_LEFT);
        Label iconLbl = new Label("🎟");
        iconLbl.setStyle("-fx-font-size: 18px;");
        Label lblCode = new Label(c.getCode());
        lblCode.setStyle(
                "-fx-font-weight: 700; -fx-font-size: 14px;" +
                        "-fx-text-fill: #f59e0b; -fx-font-family: 'Courier New';");
        codeRow.getChildren().addAll(iconLbl, lblCode);

        // Pourcentage
        Label lblPct = new Label("−" + (int) c.getPourcentage() + "%");
        lblPct.setStyle(
                "-fx-font-weight: 700; -fx-font-size: 34px;" +
                        "-fx-text-fill: #3b82f6; -fx-font-family: 'Georgia';");

        // Description
        if (c.getDescription() != null && !c.getDescription().isBlank()) {
            Label lblDesc = new Label(c.getDescription());
            lblDesc.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b; -fx-wrap-text: true;");
            lblDesc.setMaxWidth(224);
            card.getChildren().add(lblDesc);
        }

        // Dates
        String dateDeb = c.getDateDebut() != null ? c.getDateDebut().toString() : "";
        String dateFin = c.getDateFin()   != null ? c.getDateFin().toString()   : "";
        HBox dateRow = new HBox(6);
        dateRow.setAlignment(Pos.CENTER_LEFT);
        Label calIcon = new Label("📅");
        calIcon.setStyle("-fx-font-size: 11px;");
        Label lblDates = new Label(dateDeb + " → " + dateFin);
        lblDates.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b; -fx-font-family: 'Courier New';");
        dateRow.getChildren().addAll(calIcon, lblDates);

        // Badge statut
        String statut = c.getStatut() != null ? c.getStatut() : "";
        String badgeStyle = switch (statut) {
            case "active"   -> "-fx-background-color: #dcfce7; -fx-text-fill: #16a34a;";
            case "expire"   -> "-fx-background-color: #fee2e2; -fx-text-fill: #dc2626;";
            default         -> "-fx-background-color: #f1f5f9; -fx-text-fill: #64748b;";
        };
        Label lblStatut = new Label("● " + statut);
        lblStatut.setStyle(badgeStyle +
                "-fx-font-size: 11px; -fx-padding: 3 12; -fx-background-radius: 20; -fx-font-weight: 700;");

        card.getChildren().addAll(codeRow, lblPct, dateRow, lblStatut);
        return card;
    }

    private void selectionner(Coupon c) {
        couponSelectionne = c;
        codeField.setText(c.getCode());
        descriptionField.setText(c.getDescription() != null ? c.getDescription() : "");
        pourcentageField.setText(String.valueOf((int) c.getPourcentage()));
        maxUtilField.setText(String.valueOf(c.getMaxUtilisation()));
        statutField.setValue(c.getStatut());
        dateDebutPicker.setValue(c.getDateDebut());
        dateFinPicker.setValue(c.getDateFin());
        hideMsg();
        // Rafraîchir les cards pour mettre à jour la sélection visuelle
        chargerCoupons();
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
        if (codeField.getText().isBlank())           { showErr("Code obligatoire.");         return false; }
        if (pourcentageField.getText().isBlank())    { showErr("Pourcentage obligatoire.");   return false; }
        if (maxUtilField.getText().isBlank())         { showErr("Limite obligatoire.");        return false; }
        if (dateDebutPicker.getValue() == null)       { showErr("Date début obligatoire.");   return false; }
        if (dateFinPicker.getValue() == null)         { showErr("Date fin obligatoire.");     return false; }
        if (!dateFinPicker.getValue().isAfter(dateDebutPicker.getValue()))
        { showErr("Date fin doit être après date début."); return false; }
        return true;
    }

    private void showErr(String m) {
        msgLabel.setText("⚠ " + m);
        msgLabel.setStyle(
                "-fx-text-fill: #dc2626; -fx-background-color: #fee2e2;" +
                        "-fx-padding: 8 12; -fx-background-radius: 8; -fx-font-size: 12px;");
        msgLabel.setVisible(true); msgLabel.setManaged(true);
    }

    private void showOk(String m) {
        msgLabel.setText("✓ " + m);
        msgLabel.setStyle(
                "-fx-text-fill: #16a34a; -fx-background-color: #dcfce7;" +
                        "-fx-padding: 8 12; -fx-background-radius: 8; -fx-font-size: 12px;");
        msgLabel.setVisible(true); msgLabel.setManaged(true);
    }

    private void hideMsg() {
        msgLabel.setVisible(false); msgLabel.setManaged(false);
    }
}
