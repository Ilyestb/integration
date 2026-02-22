package controllers;

import entities.Event;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import services.ServiceEvent;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class EventListController implements Initializable {

    // ── Table ─────────────────────────────────────────────────
    @FXML private TableView<Event>              eventTable;
    @FXML private TableColumn<Event, Integer>   colId;
    @FXML private TableColumn<Event, String>    colTitre;
    @FXML private TableColumn<Event, String>    colLieu;
    @FXML private TableColumn<Event, String>    colDateEvent;
    @FXML private TableColumn<Event, String>    colDateFin;
    @FXML private TableColumn<Event, Integer>   colCapacite;
    @FXML private TableColumn<Event, Double>    colPrix;
    @FXML private TableColumn<Event, String>    colStatut;
    @FXML private TableColumn<Event, Void>      colActions;

    // ── Toolbar ───────────────────────────────────────────────
    @FXML private TextField            searchField;
    @FXML private ComboBox<String>     filterStatut;
    @FXML private Label                countLabel;

    // ── Data ──────────────────────────────────────────────────
    private final ServiceEvent serviceEvent = new ServiceEvent();
    private ObservableList<Event> allEvents = FXCollections.observableArrayList();

    // ─────────────────────────────────────────────────────────
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        setupFilters();
        loadData();
        if (searchField != null)
            searchField.textProperty().addListener((obs, old, val) -> applyFilter());
    }

    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idEvent"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colLieu.setCellValueFactory(new PropertyValueFactory<>("lieu"));
        colCapacite.setCellValueFactory(new PropertyValueFactory<>("capacite"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));

        colDateEvent.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateEvent() != null
                        ? cell.getValue().getDateEvent().toString() : "—"));
        colDateFin.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDateFin() != null
                        ? cell.getValue().getDateFin().toString() : "—"));

        // Badge statut
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(statut);
                badge.getStyleClass().clear();
                switch (statut) {
                    case "active"  -> badge.getStyleClass().add("badge-active");
                    case "annule"  -> badge.getStyleClass().add("badge-expired");
                    case "complet" -> badge.getStyleClass().add("badge-full");
                    default        -> badge.getStyleClass().add("badge-inactive");
                }
                setGraphic(badge); setText(null);
            }
        });

        // Boutons actions
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit   = new Button("✏ Modifier");
            private final Button btnDelete = new Button("🗑");
            {
                btnEdit.setStyle("-fx-background-color: #7b9ef022; -fx-text-fill: #7b9ef0; -fx-font-size:11px; -fx-padding: 5 10; -fx-background-radius:6; -fx-border-color:#7b9ef044; -fx-border-radius:6; -fx-cursor:hand;");
                btnDelete.setStyle("-fx-background-color: rgba(232,125,125,0.1); -fx-text-fill: #e87d7d; -fx-font-size:11px; -fx-padding: 5 8; -fx-background-radius:6; -fx-cursor:hand;");
                btnEdit.setOnAction(e -> handleEdit(getTableView().getItems().get(getIndex()), e));
                btnDelete.setOnAction(e -> handleDeleteRow(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                HBox box = new HBox(6, btnEdit, btnDelete);
                box.setAlignment(Pos.CENTER);
                setGraphic(box);
            }
        });
    }


    @FXML
    private void handleMap() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/event/mapevent.fxml")
            );
            Parent root = loader.load();
            Stage stage = (Stage) eventTable.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 720));
            stage.setTitle("Carte des Événements");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupFilters() {
        if (filterStatut != null) {
            filterStatut.setItems(FXCollections.observableArrayList(
                    "Tous", "active", "inactive", "complet", "annule"
            ));
            filterStatut.setValue("Tous");
            filterStatut.setOnAction(e -> applyFilter());
        }
    }

    private void loadData() {
        try {
            allEvents = FXCollections.observableArrayList(serviceEvent.getAllEvents());
            eventTable.setItems(allEvents);
            updateCount(allEvents.size());
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de charger les événements : " + e.getMessage());
        }
    }

    private void applyFilter() {
        String search = searchField != null ? searchField.getText().toLowerCase().trim() : "";
        String statut = filterStatut != null ? filterStatut.getValue() : "Tous";

        List<Event> filtered = allEvents.stream()
                .filter(e -> search.isEmpty()
                        || e.getTitre().toLowerCase().contains(search)
                        || (e.getLieu() != null && e.getLieu().toLowerCase().contains(search)))
                .filter(e -> "Tous".equals(statut) || statut.equals(e.getStatut()))
                .collect(Collectors.toList());

        eventTable.setItems(FXCollections.observableArrayList(filtered));
        updateCount(filtered.size());
    }

    private void updateCount(int count) {
        if (countLabel != null)
            countLabel.setText(count + " événement" + (count > 1 ? "s" : ""));
    }

    private void handleEdit(Event e, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/event/updateevent.fxml"));
            Parent root = loader.load();
            GestionEventController ctrl = loader.getController();
            ctrl.initData(e);
            getStage(event).getScene().setRoot(root);
        } catch (IOException ex) {
            showAlert("Erreur", "Impossible d'ouvrir le formulaire : " + ex.getMessage());
        }
    }

    private void handleDeleteRow(Event e) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer la suppression");
        confirm.setHeaderText("Supprimer « " + e.getTitre() + " » ?");
        confirm.setContentText("Cette action est irréversible.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                serviceEvent.supprimer(e.getIdEvent());
                allEvents.remove(e);
                applyFilter();
            } catch (SQLException ex) {
                showAlert("Erreur", "Suppression échouée : " + ex.getMessage());
            }
        }
    }

    // ── Navigation FXML ───────────────────────────────────────
    @FXML private void handleDashboard(ActionEvent event) { navigateTo("/dashboard.fxml", event); }
    @FXML private void handleOffres(ActionEvent event)    { navigateTo("/offre/listoffre.fxml", event); }
    @FXML private void handleAdd(ActionEvent event)       { navigateTo("/event/addevent.fxml", event); }
    @FXML private void handleFilter(ActionEvent event)    { applyFilter(); }

    private void navigateTo(String path, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            getStage(event).getScene().setRoot(root);
        } catch (IOException e) {
            System.err.println("Erreur navigation : " + e.getMessage());
        }
    }

    private Stage getStage(ActionEvent event) {
        return (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }

}
