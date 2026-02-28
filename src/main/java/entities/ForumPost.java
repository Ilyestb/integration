package entities;

import java.sql.Timestamp;

public class ForumPost {
    private int id_post;
    private String titre;
    private String contenu;
    private String categorie;
    private int id_utilisateur;
    private Timestamp date_creation;
    private int likes;

    public ForumPost(int id_post, String titre, String contenu, String categorie,
                     int id_utilisateur, Timestamp date_creation, int likes) {
        this.id_post = id_post;
        this.titre = titre;
        this.contenu = contenu;
        this.categorie = categorie;
        this.id_utilisateur = id_utilisateur;
        this.date_creation = date_creation;
        this.likes = likes;
    }

    public ForumPost(String titre, String contenu, String categorie, int id_utilisateur) {
        this.titre = titre;
        this.contenu = contenu;
        this.categorie = categorie;
        this.id_utilisateur = id_utilisateur;
        this.date_creation = new Timestamp(System.currentTimeMillis());
        this.likes = 0;
    }

    public ForumPost() {
        this.date_creation = new Timestamp(System.currentTimeMillis());
        this.likes = 0;
    }

    // Getters et Setters
    public int getId_post() { return id_post; }
    public void setId_post(int id_post) { this.id_post = id_post; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public int getId_utilisateur() { return id_utilisateur; }
    public void setId_utilisateur(int id_utilisateur) { this.id_utilisateur = id_utilisateur; }
    public Timestamp getDate_creation() { return date_creation; }
    public void setDate_creation(Timestamp date_creation) { this.date_creation = date_creation; }
    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    @Override
    public String toString() {
        return "ForumPost{" + "id_post=" + id_post + ", titre='" + titre + '\'' + ", categorie='" + categorie + '\'' + '}';
    }
}