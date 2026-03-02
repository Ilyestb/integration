package entities;

import java.sql.Date;

public class ReservationEvent {

    private int idReservation;
    private int idEvent;
    private String titreEvent;
    private Date dateReservation;
    private String statut;

    // ─────────────────────────────────────────────
    // Constructeur complet (lecture depuis DB)
    // ─────────────────────────────────────────────
    public ReservationEvent(int idReservation, int idEvent, String titreEvent,
                            Date dateReservation, String statut) {
        this.idReservation = idReservation;
        this.idEvent = idEvent;
        this.titreEvent = titreEvent;
        this.dateReservation = dateReservation;
        this.statut = statut;
    }

    // ─────────────────────────────────────────────
    // Constructeur pour insertion (sans id auto)
    // ─────────────────────────────────────────────
    public ReservationEvent(int idEvent, String titreEvent,
                            Date dateReservation, String statut) {
        this.idEvent = idEvent;
        this.titreEvent = titreEvent;
        this.dateReservation = dateReservation;
        this.statut = statut;
    }

    // ─────────────────────────────────────────────
    // Constructeur vide
    // ─────────────────────────────────────────────
    public ReservationEvent() {
    }

    // ─────────────────────────────────────────────
    // Getters & Setters
    // ─────────────────────────────────────────────

    public int getIdReservation() {
        return idReservation;
    }

    public void setIdReservation(int idReservation) {
        this.idReservation = idReservation;
    }

    public int getIdEvent() {
        return idEvent;
    }

    public void setIdEvent(int idEvent) {
        this.idEvent = idEvent;
    }

    public String getTitreEvent() {
        return titreEvent;
    }

    public void setTitreEvent(String titreEvent) {
        this.titreEvent = titreEvent;
    }

    public Date getDateReservation() {
        return dateReservation;
    }

    public void setDateReservation(Date dateReservation) {
        this.dateReservation = dateReservation;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    // ─────────────────────────────────────────────
    // toString()
    // ─────────────────────────────────────────────
    @Override
    public String toString() {
        return "ReservationEvent{" +
                "idReservation=" + idReservation +
                ", idEvent=" + idEvent +
                ", titreEvent='" + titreEvent + '\'' +
                ", dateReservation=" + dateReservation +
                ", statut='" + statut + '\'' +
                '}';
    }
}