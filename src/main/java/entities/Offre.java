package entities;
import java.sql.Date;

public class Offre {
    private int idOffre, placesDisponibles;
    private String titre, description, typeOffre, statut, image;
    private double prix;
    private Date dateDebut, dateFin;

    public Offre() {}
    public Offre(int id, String t, String d, String type, double p, Date d1, Date d2, String s, int pl, String img) {
        this.idOffre = id; this.titre = t; this.description = d; this.typeOffre = type;
        this.prix = p; this.dateDebut = d1; this.dateFin = d2; this.statut = s;
        this.placesDisponibles = pl; this.image = img;
    }
    // Getters
    public int getIdOffre() { return idOffre; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public String getTypeOffre() { return typeOffre; }
    public double getPrix() { return prix; }
    public Date getDateDebut() { return dateDebut; }
    public Date getDateFin() { return dateFin; }
    public String getStatut() { return statut; }
    public int getPlacesDisponibles() { return placesDisponibles; }
    public String getImage() { return image; }
}