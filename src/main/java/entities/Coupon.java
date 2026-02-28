package entities;

import java.time.LocalDate;

public class Coupon {

    private int idCoupon;
    private String code;
    private String description;
    private double pourcentage;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private int nbUtilisation;
    private int maxUtilisation;
    private String statut; // active / inactive

    // ===== Constructeur vide =====
    public Coupon() {}

    // ===== Constructeur complet =====
    public Coupon(int idCoupon, String code, String description,
                  double pourcentage, LocalDate dateDebut, LocalDate dateFin,
                  int nbUtilisation, int maxUtilisation, String statut) {
        this.idCoupon = idCoupon;
        this.code = code;
        this.description = description;
        this.pourcentage = pourcentage;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.nbUtilisation = nbUtilisation;
        this.maxUtilisation = maxUtilisation;
        this.statut = statut;
    }

    // ===== Getters =====
    public int getIdCoupon() {
        return idCoupon;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public double getPourcentage() {
        return pourcentage;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public int getNbUtilisation() {
        return nbUtilisation;
    }

    public int getMaxUtilisation() {
        return maxUtilisation;
    }

    public String getStatut() {
        return statut;
    }

    // ===== Setters =====
    public void setIdCoupon(int idCoupon) {
        this.idCoupon = idCoupon;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPourcentage(double pourcentage) {
        this.pourcentage = pourcentage;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public void setNbUtilisation(int nbUtilisation) {
        this.nbUtilisation = nbUtilisation;
    }

    public void setMaxUtilisation(int maxUtilisation) {
        this.maxUtilisation = maxUtilisation;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    // ===== Validation =====
    public boolean estValide() {
        LocalDate today = LocalDate.now();

        if (!"active".equalsIgnoreCase(statut)) return false;
        if (today.isBefore(dateDebut)) return false;
        if (today.isAfter(dateFin)) return false;
        if (nbUtilisation >= maxUtilisation) return false;

        return true;
    }

    // ===== Calcul réduction =====
    public double appliquerReduction(double prix) {
        return prix - (prix * pourcentage / 100.0);
    }
}
