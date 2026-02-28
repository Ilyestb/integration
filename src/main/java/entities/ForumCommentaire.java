package entities;

import java.sql.Timestamp;

public class ForumCommentaire {
    private int id_commentaire;
    private int id_post;
    private int id_utilisateur;
    private String contenu;
    private Timestamp date_envoi;
    private int likes;

    public ForumCommentaire(int id_commentaire, int id_post, int id_utilisateur,
                            String contenu, Timestamp date_envoi, int likes) {
        this.id_commentaire = id_commentaire;
        this.id_post = id_post;
        this.id_utilisateur = id_utilisateur;
        this.contenu = contenu;
        this.date_envoi = date_envoi;
        this.likes = likes;
    }

    public ForumCommentaire(int id_post, int id_utilisateur, String contenu,
                            Timestamp date_envoi, int likes) {
        this.id_post = id_post;
        this.id_utilisateur = id_utilisateur;
        this.contenu = contenu;
        this.date_envoi = date_envoi;
        this.likes = likes;
    }

    public ForumCommentaire() {
        this.date_envoi = new Timestamp(System.currentTimeMillis());
        this.likes = 0;
    }

    public int getId_commentaire() { return id_commentaire; }
    public void setId_commentaire(int id_commentaire) { this.id_commentaire = id_commentaire; }

    public int getId_post() { return id_post; }
    public void setId_post(int id_post) { this.id_post = id_post; }

    public int getId_utilisateur() { return id_utilisateur; }
    public void setId_utilisateur(int id_utilisateur) { this.id_utilisateur = id_utilisateur; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public Timestamp getDate_envoi() { return date_envoi; }
    public void setDate_envoi(Timestamp date_envoi) { this.date_envoi = date_envoi; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    @Override
    public String toString() {
        return "ForumCommentaire{" +
                "id_commentaire=" + id_commentaire +
                ", contenu='" + contenu + '\'' +
                ", date_envoi=" + date_envoi +
                ", likes=" + likes +
                '}';
    }
}