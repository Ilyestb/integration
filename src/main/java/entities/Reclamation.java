package entities;

import java.time.LocalDateTime;

public class Reclamation {

    public enum TypeReclamation {
        voyage, excursion, reservation, visa
    }

    public enum StatutReclamation {
        en_cours, traitee, rejetee
    }

    private int id_reclamation;
    private String sujet;
    private TypeReclamation type;
    private String description;
    private LocalDateTime date_reclamation;
    private StatutReclamation statut;

    private int id_utilisateur;
    private Utilisateur utilisateur;

    // ✅ NOUVEAU : réponse admin + date réponse (dans la même table reclamation)
    private String reponse_admin;
    private LocalDateTime date_reponse;

    public Reclamation() {
        this.date_reclamation = LocalDateTime.now();
        this.statut = StatutReclamation.en_cours;
    }

    public Reclamation(String sujet, String description, TypeReclamation type, int id_utilisateur) {
        this.sujet = sujet;
        this.description = description;
        this.type = type;
        this.id_utilisateur = id_utilisateur;
        this.date_reclamation = LocalDateTime.now();
        this.statut = StatutReclamation.en_cours;
    }

    public int getId_reclamation() { return id_reclamation; }
    public void setId_reclamation(int id_reclamation) { this.id_reclamation = id_reclamation; }

    public int getId() { return id_reclamation; }
    public void setId(int id) { this.id_reclamation = id; }

    public String getSujet() { return sujet; }
    public void setSujet(String sujet) { this.sujet = sujet; }

    public String getTitre() { return sujet; }
    public void setTitre(String titre) { this.sujet = titre; }

    public TypeReclamation getType() { return type; }
    public void setType(TypeReclamation type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDate_reclamation() { return date_reclamation; }
    public void setDate_reclamation(LocalDateTime date_reclamation) { this.date_reclamation = date_reclamation; }

    public LocalDateTime getDateCreation() { return date_reclamation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.date_reclamation = dateCreation; }

    public StatutReclamation getStatut() { return statut; }
    public void setStatut(StatutReclamation statut) { this.statut = statut; }

    public void setStatut(String statut) {
        try {
            this.statut = StatutReclamation.valueOf(statut.toLowerCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            this.statut = StatutReclamation.en_cours;
        }
    }

    public int getId_utilisateur() { return id_utilisateur; }
    public void setId_utilisateur(int id_utilisateur) { this.id_utilisateur = id_utilisateur; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        if (utilisateur != null) {
            this.id_utilisateur = utilisateur.getId_utilisateur();
        }
    }

    // ✅ NOUVEAU getters/setters
    public String getReponse_admin() { return reponse_admin; }
    public void setReponse_admin(String reponse_admin) { this.reponse_admin = reponse_admin; }

    public LocalDateTime getDate_reponse() { return date_reponse; }
    public void setDate_reponse(LocalDateTime date_reponse) { this.date_reponse = date_reponse; }

    @Override
    public String toString() {
        return "Reclamation{" +
                "id=" + id_reclamation +
                ", sujet='" + sujet + '\'' +
                ", type=" + type +
                ", statut=" + statut +
                ", date=" + date_reclamation +
                ", reponse_admin=" + (reponse_admin != null ? "oui" : "non") +
                '}';
    }
}