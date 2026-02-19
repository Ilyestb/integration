package controllers;

import entities.Offre;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import services.ServiceOffre;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class OffreListController implements Initializable {

    // ── Table ─────────────────────────────────────────────────
    @FXML private TableView<Offre>          offreTable;
    @FXML private TableColumn<Offre, Integer> colId;
    @FXML private TableColumn<Offre, String>  colTitre;
    @FXML private TableColumn<Offre, String>  colType;
    @FXML private TableColumn<Offre, Double>  colPrix;
    @FXML private TableColumn<Offre, String>  colDateDebut;
    @FXML private TableColumn<Offre, String>  colDateFin;
    @FXML private TableColumn<Offre, Integer> colPlaces;
    @FXML private TableColumn<Offre, String>  colStatut;
    @FXML private TableColumn<Offre, Void>    colActions;

    // ── Toolbar ───────────────────────────────────────────────
    @FXML private TextField            searchField;
    @FXML private ComboBox<String>     filterType;
    @FXML private ComboBox<String>     filterStatut;
    @FXML private Label                countLabel;

    // ── Data ──────────────────────────────────────────────────
    private final ServiceOffre serviceOffre = new ServiceOffre();
    private ObservableList<Offre> allOffres  = FXCollections.observableArrayList();

    // ─────────────────────────────────────────────────────────
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        setupFilters();
        loadData();

        // Recherche en temps réel
        if (searchField != null) {
            searchField.textProperty().addListener((obs, old, val) -> applyFilter());
        }
    }

    // ── Setup colonnes ────────────────────────────────────────
    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idOffre"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeOffre"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));

        colDateDebut.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateDebut() != null
                        ? cell.getValue().getDateDebut().toString() : "—"));

        colDateFin.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateFin() != null
                        ? cell.getValue().getDateFin().toString() : "—"));

        colPlaces.setCellValueFactory(new PropertyValueFactory<>("placesDisponibles"));

        // Colonne statut avec badge coloré
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(statut);
                badge.getStyleClass().clear();
                switch (statut) {
                    case "Actif"   -> badge.getStyleClass().add("badge-active");
                    case "Expiré"  -> badge.getStyleClass().add("badge-expired");
                    case "Complet" -> badge.getStyleClass().add("badge-full");
                    default        -> badge.getStyleClass().add("badge-inactive");
                }
                setGraphic(badge);
                setText(null);
            }
        });

        // Colonne actions : boutons Modifier / Supprimer
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit   = new Button("✏ Modifier");
            private final Button btnDelete = new Button("🗑");

            {
                btnEdit.getStyleClass().add("btn-primary");
                btnEdit.setStyle("-fx-font-size:11px; -fx-padding: 5 10;");
                btnDelete.getStyleClass().add("btn-danger");
                btnDelete.setStyle("-fx-font-size:11px; -fx-padding: 5 8;");

                btnEdit.setOnAction(e -> {
                    Offre o = getTableView().getItems().get(getIndex());
                    handleEdit(o, e);
                });
                btnDelete.setOnAction(e -> {
                    Offre o = getTableView().getItems().get(getIndex());
                    handleDeleteRow(o);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(6, btnEdit, btnDelete);
                box.setAlignment(javafx.geometry.Pos.CENTER);
                setGraphic(box);
            }
        });
    }

    // ── Setup filtres ComboBox ────────────────────────────────
    private void setupFilters() {
        if (filterType != null) {
            filterType.setItems(FXCollections.observableArrayList(
                    "Tous", "voyage", "excursion", "vol", "hebergement", "circuit", "croisiere"
            ));
            filterType.setValue("Tous");
            filterType.setOnAction(e -> applyFilter());
        }
        if (filterStatut != null) {
            filterStatut.setItems(FXCollections.observableArrayList(
                    "Tous", "active", "inactive", "expire", "complet"
            ));
            filterStatut.setValue("Tous");
            filterStatut.setOnAction(e -> applyFilter());
        }
    }

    // ── Charger les données ───────────────────────────────────
    private void loadData() {
        try {
            List<Offre> list = serviceOffre.getAllOffres();
            allOffres = FXCollections.observableArrayList(list);
            offreTable.setItems(allOffres);
            updateCount(allOffres.size());
        } catch (SQLException e) {
            showAlert("Erreur chargement", "Impossible de charger les offres : " + e.getMessage());
        }
    }

    // ── Filtrer ───────────────────────────────────────────────
    private void applyFilter() {
        String search = searchField != null ? searchField.getText().toLowerCase().trim() : "";
        String type   = filterType   != null ? filterType.getValue()   : "Tous";
        String statut = filterStatut != null ? filterStatut.getValue() : "Tous";

        List<Offre> filtered = allOffres.stream()
                .filter(o -> search.isEmpty()
                        || o.getTitre().toLowerCase().contains(search)
                        || (o.getDescription() != null && o.getDescription().toLowerCase().contains(search)))
                .filter(o -> "Tous".equals(type)   || type.equals(o.getTypeOffre()))
                .filter(o -> "Tous".equals(statut) || statut.equals(o.getStatut()))
                .collect(Collectors.toList());

        offreTable.setItems(FXCollections.observableArrayList(filtered));
        updateCount(filtered.size());
    }

    private void updateCount(int count) {
        if (countLabel != null) countLabel.setText(count + " offre" + (count > 1 ? "s" : ""));
    }

    // ── Actions boutons inline ────────────────────────────────
    private void handleEdit(Offre o, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/offre/updateoffre.fxml"));
            Parent root = loader.load();
            GestionOffreController ctrl = loader.getController();
            ctrl.initData(o);
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir le formulaire : " + e.getMessage());
        }
    }

    private void handleDeleteRow(Offre o) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer la suppression");
        confirm.setHeaderText("Supprimer « " + o.getTitre() + " » ?");
        confirm.setContentText("Cette action est irréversible.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                serviceOffre.supprimer(o.getIdOffre());
                allOffres.remove(o);
                applyFilter();
            } catch (SQLException e) {
                showAlert("Erreur", "Suppression échouée : " + e.getMessage());
            }
        }
    }

    // ── Boutons de navigation (FXML onAction) ─────────────────
    @FXML
    private void handleDashboard(ActionEvent event) {
        navigateTo("/dashboard.fxml", event);
    }

    @FXML
    private void handleEvents(ActionEvent event) {
        navigateTo("/event/listevent.fxml", event);
    }

    @FXML
    private void handleAdd(ActionEvent event) {
        navigateTo("/offre/addoffre.fxml", event);
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        applyFilter();
    }

    // ── Helper navigation ─────────────────────────────────────
    private void navigateTo(String path, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            System.err.println("Erreur navigation vers " + path + " : " + e.getMessage());
        }
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}