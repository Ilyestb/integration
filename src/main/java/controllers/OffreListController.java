package controllers;

import entities.Coupon;
import entities.Offre;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import services.PdfOffreService;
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

    @FXML private TableView<Offre>            offreTable;
    @FXML private TableColumn<Offre, Integer> colId;
    @FXML private TableColumn<Offre, String>  colTitre;
    @FXML private TableColumn<Offre, String>  colType;
    @FXML private TableColumn<Offre, Double>  colPrix;
    @FXML private TableColumn<Offre, Integer> colPlaces;
    @FXML private TableColumn<Offre, String>  colDateDebut;
    @FXML private TableColumn<Offre, String>  colDateFin;
    @FXML private TableColumn<Offre, String>  colStatut;
    @FXML private TableColumn<Offre, Void>    colActions;

    @FXML private TextField        searchField;
    @FXML private TextField        codeField;
    @FXML private ComboBox<String> filterType;
    @FXML private Label            couponMsg;
    @FXML private Label            couponBadge;
    @FXML private Label            countLabel;

    private final ServiceOffre  serviceOffre  = new ServiceOffre();
    private final ServiceCoupon serviceCoupon = new ServiceCoupon();

    private List<Offre>           allOffres;
    private ObservableList<Offre> displayedOffres;
    private Coupon couponActif = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        filterType.setItems(FXCollections.observableArrayList("Tous", "voyage", "excursion", "vol"));
        filterType.setValue("Tous");
        if (searchField != null)
            searchField.textProperty().addListener((obs, o, n) -> applyFilters());
        loadTable();
        hideCouponMsg();
    }

    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idOffre"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeOffre"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colPlaces.setCellValueFactory(new PropertyValueFactory<>("placesDisponibles"));

        colDateDebut.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getDateDebut() != null ? data.getValue().getDateDebut().toString() : "-"));
        colDateFin.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getDateFin() != null ? data.getValue().getDateFin().toString() : "-"));

        // ── Statut badge — thème clair ──────────────────────
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null); setGraphic(null); return;
                }
                String statut = ((Offre) getTableRow().getItem()).getStatut();
                if (statut == null) { setText("-"); return; }
                Label badge = new Label(statut);
                String style = switch (statut.toLowerCase()) {
                    case "active"  -> "-fx-background-color: #dcfce7; -fx-text-fill: #16a34a;";
                    case "expiree" -> "-fx-background-color: #fee2e2; -fx-text-fill: #dc2626;";
                    case "complet" -> "-fx-background-color: #fef9c3; -fx-text-fill: #ca8a04;";
                    default        -> "-fx-background-color: #f1f5f9; -fx-text-fill: #64748b;";
                };
                badge.setStyle(style + "-fx-font-size:10px; -fx-padding: 3 10; -fx-background-radius: 20; -fx-font-weight: 700;");
                setGraphic(badge); setText(null); setAlignment(Pos.CENTER);
            }
        });
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        // ── Prix — thème clair ──────────────────────────────
        colPrix.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(String.format("%.2f", item));
                setAlignment(Pos.CENTER_RIGHT);
                setStyle("-fx-text-fill: #1d4ed8; -fx-font-weight: 700;");
            }
        });

        // ── Boutons actions — thème clair ───────────────────
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnModifier  = new Button("✏ Modifier");
            private final Button btnSupprimer = new Button("🗑");
            private final HBox   hbox         = new HBox(6, btnModifier, btnSupprimer);
            {
                hbox.setAlignment(Pos.CENTER);
                btnModifier.setStyle(
                        "-fx-background-color: #eff6ff; -fx-text-fill: #3b82f6; -fx-font-size: 11px;" +
                                "-fx-padding: 4 10; -fx-background-radius: 6; -fx-border-color: #bfdbfe;" +
                                "-fx-border-radius: 6; -fx-cursor: hand;");
                btnSupprimer.setStyle(
                        "-fx-background-color: #fff5f5; -fx-text-fill: #ef4444; -fx-font-size: 11px;" +
                                "-fx-padding: 4 8; -fx-background-radius: 6; -fx-border-color: #fca5a5;" +
                                "-fx-border-radius: 6; -fx-cursor: hand;");
                btnModifier.setOnAction(e -> handleModifier(getTableView().getItems().get(getIndex()), e));
                btnSupprimer.setOnAction(e -> handleSupprimer(getTableView().getItems().get(getIndex()), e));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });
    }

    private void loadTable() {
        try {
            allOffres = serviceOffre.getAllOffres();
            displayedOffres = FXCollections.observableArrayList(allOffres);
            offreTable.setItems(displayedOffres);
            updateCount();
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de charger les offres : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML private void handleFilter(ActionEvent e) { applyFilters(); }

    private void applyFilters() {
        if (allOffres == null) return;
        String q    = searchField != null ? searchField.getText().toLowerCase().trim() : "";
        String type = filterType  != null ? filterType.getValue() : "Tous";

        List<Offre> filtered = allOffres.stream()
                .filter(o -> q.isEmpty()
                        || o.getTitre().toLowerCase().contains(q)
                        || (o.getDescription() != null && o.getDescription().toLowerCase().contains(q)))
                .filter(o -> type == null || type.equals("Tous") || type.equalsIgnoreCase(o.getTypeOffre()))
                .collect(Collectors.toList());

        displayedOffres.setAll(filtered);
        updateCount();
    }

    private void updateCount() {
        if (countLabel != null)
            countLabel.setText((displayedOffres != null ? displayedOffres.size() : 0) + " offres");
    }

    private void handleModifier(Offre offre, ActionEvent e) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/offre/updateoffre.fxml"));
            Parent root = loader.load();
            GestionOffreController ctrl = loader.getController();
            ctrl.initData(offre);
            Stage stage = (Stage) ((javafx.scene.Node) e.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException ex) {
            showAlert("Erreur", "Impossible d'ouvrir la modification : " + ex.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void handleSupprimer(Offre offre, ActionEvent e) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer la suppression");
        confirm.setHeaderText("Supprimer l'offre « " + offre.getTitre() + " » ?");
        confirm.setContentText("Cette action est irréversible.");
        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    serviceOffre.supprimer(offre.getIdOffre());
                    loadTable();
                } catch (SQLException ex) {
                    showAlert("Erreur", "Suppression impossible : " + ex.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
    }

    // ── Coupon ───────────────────────────────────────────────────
    @FXML
    private void appliquerCoupon(ActionEvent e) {
        try {
            String[] msg = {""};
            Coupon c = serviceCoupon.validerCode(codeField.getText(), msg);
            if (c != null) { couponActif = c; showCouponOk("✅  " + msg[0]); }
            else           { couponActif = null; showCouponErr(msg[0]); }
        } catch (SQLException ex) { showCouponErr("Erreur serveur : " + ex.getMessage()); }
    }

    @FXML
    private void annulerCoupon(ActionEvent e) {
        couponActif = null; codeField.clear(); hideCouponMsg();
    }

    @FXML
    private void handleExportPdf(ActionEvent e) {
        try {
            FileChooser fc = new FileChooser();
            fc.setTitle("Exporter les offres en PDF");
            fc.setInitialFileName("offres_" + java.time.LocalDate.now() + ".pdf");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier PDF (*.pdf)", "*.pdf"));
            Stage stage = (Stage) offreTable.getScene().getWindow();
            File file = fc.showSaveDialog(stage);
            if (file != null) {
                List<Offre> offresAExporter = displayedOffres != null ? displayedOffres : serviceOffre.getAllOffres();
                new PdfOffreService().exporterOffresPdf(offresAExporter, file.getAbsolutePath());
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Export réussi"); alert.setHeaderText(null);
                alert.setContentText("✅ PDF exporté avec succès !\n📄 " + file.getAbsolutePath());
                alert.showAndWait();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Erreur export PDF", "❌ " + ex.getMessage(), Alert.AlertType.ERROR);
        }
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
    private void showAlert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type, msg, ButtonType.OK);
        a.setTitle(title); a.setHeaderText(null); a.showAndWait();
    }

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

    @FXML private void handleDashboard(ActionEvent e)    { navigateTo("/dashboard.fxml", e); }
    @FXML private void handleOffres(ActionEvent e)        { navigateTo("/offre/listoffre.fxml", e); }
    @FXML private void handleEvents(ActionEvent e)        { navigateTo("/event/listevent.fxml", e); }
    @FXML private void handleReservations(ActionEvent e)  { navigateTo("/reservation/listreservation.fxml", e); }
    @FXML private void handleDeconnexion(ActionEvent e)   { navigateTo("/login.fxml", e); }
    @FXML private void handleGuides(ActionEvent e)        { navigateTo("/guide/listguide.fxml", e); }
    @FXML private void handleAdd(ActionEvent e)           { navigateTo("/offre/addoffre.fxml", e); }

    @FXML private void handleStatistiques(ActionEvent e) { navigateTo("/statistique.fxml", e); }
}
