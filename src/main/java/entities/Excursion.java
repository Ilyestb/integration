package entities;

public class Excursion {

    private int idExcursion;
    private String nom;
    private String lieu;
    private int duree;
    private double prix;
    private String description;
    private int idGuide;
    private String dateDebut;
    private String image;

    public Excursion() {
    }

    public Excursion(int idExcursion, String nom, String lieu, int duree, double prix, String description, int idGuide, String dateDebut, String image) {
        this.idExcursion = idExcursion;
        this.nom = nom;
        this.lieu = lieu;
        this.duree = duree;
        this.prix = prix;
        this.description = description;
        this.idGuide = idGuide;
        this.dateDebut = dateDebut;
        this.image = image;
    }

    public Excursion(String nom, String lieu, int duree, double prix, String description, int idGuide, String dateDebut, String image) {
        this.nom = nom;
        this.lieu = lieu;
        this.duree = duree;
        this.prix = prix;
        this.description = description;
        this.idGuide = idGuide;
        this.dateDebut = dateDebut;
        this.image = image;
    }

    // Getters et Setters
    public int getIdExcursion() {
        return idExcursion;
    }

    public void setIdExcursion(int idExcursion) {
        this.idExcursion = idExcursion;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public int getDuree() {
        return duree;
    }

    public void setDuree(int duree) {
        this.duree = duree;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getIdGuide() {
        return idGuide;
    }

    public void setIdGuide(int idGuide) {
        this.idGuide = idGuide;
    }

    public String getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(String dateDebut) {
        this.dateDebut = dateDebut;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    @Override
    public String toString() {
        return "Excursion{" +
                "idExcursion=" + idExcursion +
                ", nom='" + nom + '\'' +
                ", lieu='" + lieu + '\'' +
                ", duree=" + duree +
                ", prix=" + prix +
                ", description='" + description + '\'' +
                ", idGuide=" + idGuide +
                ", dateDebut='" + dateDebut + '\'' +
                ", image='" + image + '\'' +
                '}';
    }
}
