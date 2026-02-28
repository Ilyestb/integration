// entities/Utilisateur.java
package entities;

public class Utilisateur {
    private int id_utilisateur;  // Notez le nom dans la BD
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;   // Dans votre code
    private String telephone;
    private Role role;            // Enum pour le rôle

    public enum Role {
        client, admin, agent
    }

    // Constructeurs
    public Utilisateur() {}

    public Utilisateur(String nom, String prenom, String email, String motDePasse, String telephone) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.telephone = telephone;
        this.role = Role.client; // Rôle par défaut
    }

    // Getters et Setters avec les deux conventions pour compatibilité

    public int getId() {  // Alias pour getId_utilisateur()
        return id_utilisateur;
    }

    public int getId_utilisateur() {
        return id_utilisateur;
    }

    public void setId(int id) {
        this.id_utilisateur = id;
    }

    public void setId_utilisateur(int id_utilisateur) {
        this.id_utilisateur = id_utilisateur;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {  // Nom original
        return motDePasse;
    }

    // Alias pour compatibilité avec AuthService
    public String getPassword() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public void setPassword(String password) {
        this.motDePasse = password;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    // Pour compatibilité avec les anciens appels
    public void setRole(String roleStr) {
        try {
            this.role = Role.valueOf(roleStr.toLowerCase());
        } catch (IllegalArgumentException e) {
            this.role = Role.client;
        }
    }

    @Override
    public String toString() {
        return "Utilisateur{" +
                "id=" + id_utilisateur +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", telephone='" + telephone + '\'' +
                ", role=" + role +
                '}';
    }
}