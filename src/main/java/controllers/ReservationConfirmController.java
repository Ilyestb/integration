package controllers;

import entities.Event;
import entities.ReservationEvent;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import services.ServiceReservationEvent;

import java.net.URL;
import java.sql.SQLException;

public class ReservationConfirmController {

    @FXML private Label idReservationLabel;
    @FXML private Label idEventLabel;
    @FXML private Label titreEventLabel;
    @FXML private Label dateReservationLabel;
    @FXML private Label statutLabel;

    private ReservationEvent reservationActuelle;
    private final ServiceReservationEvent serviceReservation = new ServiceReservationEvent();

    // ─────────────────────────────────────────────
    // ✅ Initialiser avec l'événement sélectionné
    //    et sauvegarder la réservation en base
    // ─────────────────────────────────────────────
    public void initData(Event event) {
        if (event == null) {
            showAlert("Erreur", "Aucun événement sélectionné.");
            return;
        }

        System.out.println(">>> [ReservationConfirm] Event reçu : ID=" + event.getIdEvent()
                + " | Titre=" + event.getTitre());

        try {
            // ✅ Appel du service qui fait l'INSERT en base
            reservationActuelle = serviceReservation.reserver(
                    event.getIdEvent(),
                    event.getTitre()
            );

            System.out.println(">>> [ReservationConfirm] Réservation sauvegardée : ID="
                    + reservationActuelle.getIdReservation());

            // ✅ Affichage des infos dans les labels
            idReservationLabel.setText("# " + reservationActuelle.getIdReservation());
            idEventLabel.setText(String.valueOf(reservationActuelle.getIdEvent()));
            titreEventLabel.setText(reservationActuelle.getTitreEvent());
            dateReservationLabel.setText(reservationActuelle.getDateReservation().toString());
            statutLabel.setText(reservationActuelle.getStatut());

        } catch (SQLException ex) {
            ex.printStackTrace();
            showAlert("Erreur de réservation",
                    "Impossible d'enregistrer la réservation : " + ex.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // ✅ Annuler la réservation (supprime en base)
    // ─────────────────────────────────────────────
    @FXML
    private void handleAnnuler(ActionEvent event) {
        if (reservationActuelle != null && reservationActuelle.getIdReservation() > 0) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmer l'annulation");
            confirm.setHeaderText(null);
            confirm.setContentText("Voulez-vous vraiment annuler cette réservation ?");
            confirm.showAndWait().ifPresent(result -> {
                if (result == ButtonType.OK) {
                    try {
                        serviceReservation.supprimer(reservationActuelle.getIdReservation());
                        System.out.println(">>> [ReservationConfirm] Réservation annulée : ID="
                                + reservationActuelle.getIdReservation());
                        navigateTo("/front/cardevent.fxml", event);
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        showAlert("Erreur", "Impossible d'annuler la réservation : " + ex.getMessage());
                    }
                }
            });
        } else {
            navigateTo("/front/cardevent.fxml", event);
        }
    }

    // ─────────────────────────────────────────────
    // ✅ Nouvelle réservation → retour liste events
    // ─────────────────────────────────────────────
    @FXML
    private void handleNouvelleReservation(ActionEvent event) {
        navigateTo("/front/cardevent.fxml", event);
    }

    // ─────────────────────────────────────────────
    // Navigation
    // ─────────────────────────────────────────────
    private void navigateTo(String path, ActionEvent event) {
        try {
            URL location = getClass().getResource(path);
            if (location == null) {
                showAlert("Erreur navigation", "Page introuvable : " + path);
                return;
            }
            FXMLLoader loader = new FXMLLoader(location);
            Parent root = loader.load();
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Erreur navigation", ex.getMessage());
        }
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }
}