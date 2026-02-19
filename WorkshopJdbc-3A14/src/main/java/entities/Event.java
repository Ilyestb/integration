package entities;

import java.sql.Date;

public class Event {

    private int    idEvent;
    private String titre;
    private String description;
    private String lieu;
    private Date   dateEvent;
    private Date   dateFin;
    private int    capacite;
    private double prix;
    private String statut;
    private String image;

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

    public int    getIdEvent()     { return idEvent; }
    public String getTitre()       { return titre; }
    public String getDescription() { return description; }
    public String getLieu()        { return lieu; }
    public Date   getDateEvent()   { return dateEvent; }
    public Date   getDateFin()     { return dateFin; }
    public int    getCapacite()    { return capacite; }
    public double getPrix()        { return prix; }
    public String getStatut()      { return statut; }
    public String getImage()       { return image; }

    public void setIdEvent(int v)      { this.idEvent = v; }
    public void setTitre(String v)     { this.titre = v; }
    public void setDescription(String v){ this.description = v; }
    public void setLieu(String v)      { this.lieu = v; }
    public void setDateEvent(Date v)   { this.dateEvent = v; }
    public void setDateFin(Date v)     { this.dateFin = v; }
    public void setCapacite(int v)     { this.capacite = v; }
    public void setPrix(double v)      { this.prix = v; }
    public void setStatut(String v)    { this.statut = v; }
    public void setImage(String v)     { this.image = v; }
}
