package controllers;

import entities.Promotion;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import services.ServicePromotion;

import java.sql.Date;
import java.util.List;

public class GestionPromoController {

    @FXML private TextField idOffreField;
    @FXML private TextField codeField;
    @FXML private TextField reductionField;
    @FXML private TextField conditionField;
    @FXML private DatePicker dateDebutPicker;
    @FXML private DatePicker dateFinPicker;
    @FXML private TextField statutField;

    @FXML private TableView<Promotion> promoTable;
    @FXML private TableColumn<Promotion, Integer> colIdOffre;
    @FXML private TableColumn<Promotion, String> colCode;
    @FXML private TableColumn<Promotion, Integer> colReduction;
    @FXML private TableColumn<Promotion, String> colCondition;
    @FXML private TableColumn<Promotion, Date> colDateDebut;
    @FXML private TableColumn<Promotion, Date> colDateFin;
    @FXML private TableColumn<Promotion, String> colStatut;

    private ServicePromotion service = new ServicePromotion();
    private String ancienCode = null;
    private ObservableList<Promotion> promoList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colIdOffre.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getIdOffre()).asObject());
        colCode.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCodePromo()));
        colReduction.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getPourcentageReduction()).asObject());
        colCondition.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getConditionSpecifique()));
        colDateDebut.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getDateDebut()));
        colDateFin.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getDateFin()));
        colStatut.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatut()));

        promoTable.setItems(promoList);

        promoTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                idOffreField.setText(String.valueOf(selected.getIdOffre()));
                codeField.setText(selected.getCodePromo());
                reductionField.setText(String.valueOf(selected.getPourcentageReduction()));
                conditionField.setText(selected.getConditionSpecifique());
                dateDebutPicker.setValue(selected.getDateDebut().toLocalDate());
                dateFinPicker.setValue(selected.getDateFin().toLocalDate());
                statutField.setText(selected.getStatut());
                ancienCode = selected.getCodePromo();
            }
        });

        chargerPromos();
    }

    @FXML
    private void ajouterPromo() {
        try {
            Promotion p = new Promotion(
                    Integer.parseInt(idOffreField.getText()),
                    codeField.getText(),
                    Integer.parseInt(reductionField.getText()),
                    conditionField.getText(),
                    Date.valueOf(dateDebutPicker.getValue()),
                    Date.valueOf(dateFinPicker.getValue()),
                    statutField.getText()
            );
            service.ajouter(p);
            alert("✅ Promotion ajoutée !");
            chargerPromos();
        } catch (Exception e) {
            alert("❌ Erreur: " + e.getMessage());
        }
    }

    @FXML
    private void modifierPromo() {
        if (ancienCode == null) {
            alert("❌ Sélectionnez une promotion à modifier !");
            return;
        }
        try {
            Promotion p = new Promotion(
                    Integer.parseInt(idOffreField.getText()),
                    codeField.getText(),
                    Integer.parseInt(reductionField.getText()),
                    conditionField.getText(),
                    Date.valueOf(dateDebutPicker.getValue()),
                    Date.valueOf(dateFinPicker.getValue()),
                    statutField.getText()
            );
            service.modifier(p, ancienCode);
            alert("✅ Promotion modifiée !");
            chargerPromos();
            ancienCode = null;
        } catch (Exception e) {
            alert("❌ Erreur: " + e.getMessage());
        }
    }

    @FXML
    private void supprimerPromo() {
        if (ancienCode == null) {
            alert("❌ Sélectionnez une promotion à supprimer !");
            return;
        }
        try {
            service.supprimer(Integer.parseInt(idOffreField.getText()), ancienCode);
            alert("✅ Promotion supprimée !");
            chargerPromos();
            ancienCode = null;
        } catch (Exception e) {
            alert("❌ Erreur: " + e.getMessage());
        }
    }

    private void chargerPromos() {
        try {
            promoList.clear();
            List<Promotion> liste = service.listerToutes();
            promoList.addAll(liste);
        } catch (Exception e) {
            alert("❌ Erreur: " + e.getMessage());
        }
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setContentText(msg);
        a.showAndWait();
    }
}
