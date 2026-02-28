package entities;

import java.sql.Date;

public class Event {

    private int idEvent;
    private String titre;
    private String description;
    private String lieu;
    private Date dateEvent;
    private Date dateFin;
    private int capacite;
    private double prix;
    private String statut;  // "active" ou "expire"
    private String image;   // chemin ou URL de l'image

    // ─── Constructeurs ──────────────────────────────
    public Event() {}

    public Event(int idEvent, String titre, String description, String lieu,
                 Date dateEvent, Date dateFin, int capacite, double prix,
                 String statut, String image) {
        this.idEvent     = idEvent;
        this.titre       = titre;
        this.description = description;
        this.lieu        = lieu;
        this.dateEvent   = dateEvent;
        this.dateFin     = dateFin;
        this.capacite    = capacite;
        this.prix        = prix;
        this.statut      = statut;
        this.image       = image;
    }

    // ─── Getters ───────────────────────────────────
    public int getIdEvent()       { return idEvent; }
    public String getTitre()      { return titre; }
    public String getDescription(){ return description; }
    public String getLieu()       { return lieu; }
    public Date getDateEvent()    { return dateEvent; }
    public Date getDateFin()      { return dateFin; }
    public int getCapacite()      { return capacite; }
    public double getPrix()       { return prix; }
    public String getStatut()     { return statut; }
    public String getImage()      { return image; }

    // ─── Setters ───────────────────────────────────
    public void setIdEvent(int idEvent)         { this.idEvent = idEvent; }
    public void setTitre(String titre)          { this.titre = titre; }
    public void setDescription(String description){ this.description = description; }
    public void setLieu(String lieu)            { this.lieu = lieu; }
    public void setDateEvent(Date dateEvent)    { this.dateEvent = dateEvent; }
    public void setDateFin(Date dateFin)        { this.dateFin = dateFin; }
    public void setCapacite(int capacite)       { this.capacite = capacite; }
    public void setPrix(double prix)            { this.prix = prix; }
    public void setStatut(String statut)        { this.statut = statut; }
    public void setImage(String image)          { this.image = image; }

    public String getImagePath() {
        // Si image est vide ou null, retourner un chemin par défaut
        if (image == null || image.isEmpty()) {
            return "/images/default-event.png"; // chemin par défaut dans ton projet resources
        }
        return image;
    }
}