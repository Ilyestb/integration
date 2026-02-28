package entities;

import java.time.LocalDateTime;

public class ReponseReclamation {
    private int id_reponse;
    private int id_reclamation;
    private int id_utilisateur;
    private String contenu;
    private LocalDateTime dateReponse;
    private boolean estAdmin;

    // Constructeurs
    public ReponseReclamation() {
        this.dateReponse = LocalDateTime.now();
    }

    public ReponseReclamation(int id_reclamation, int id_utilisateur, String contenu, boolean estAdmin) {
        this.id_reclamation = id_reclamation;
        this.id_utilisateur = id_utilisateur;
        this.contenu = contenu;
        this.estAdmin = estAdmin;
        this.dateReponse = LocalDateTime.now();
    }

    // Getters et Setters
    public int getId_reponse() {
        return id_reponse;
    }

    public void setId_reponse(int id_reponse) {
        this.id_reponse = id_reponse;
    }

    public int getId_reclamation() {
        return id_reclamation;
    }

    public void setId_reclamation(int id_reclamation) {
        this.id_reclamation = id_reclamation;
    }

    public int getId_utilisateur() {
        return id_utilisateur;
    }

    public void setId_utilisateur(int id_utilisateur) {
        this.id_utilisateur = id_utilisateur;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public LocalDateTime getDateReponse() {
        return dateReponse;
    }

    public void setDateReponse(LocalDateTime dateReponse) {
        this.dateReponse = dateReponse;
    }

    public boolean getEstAdmin() {
        return estAdmin;
    }

    public void setEstAdmin(boolean estAdmin) {
        this.estAdmin = estAdmin;
    }
}