package entities;

public class GuideLocal {

    private int idGuide;
    private String nom;
    private String langue;
    private int experience;
    private String contact;
    private boolean disponibilite;


    public GuideLocal() {
    }

    public GuideLocal(int idGuide, String nom, String langue, int experience, String contact, boolean disponibilite) {
        this.idGuide = idGuide;
        this.nom = nom;
        this.langue = langue;
        this.experience = experience;
        this.contact = contact;
        this.disponibilite = disponibilite;
    }

    public GuideLocal(String nom, String langue, int experience, String contact, boolean disponibilite) {
        this.nom = nom;
        this.langue = langue;
        this.experience = experience;
        this.contact = contact;
        this.disponibilite = disponibilite;
    }

    public boolean isDisponibilite() {
        return disponibilite;
    }

    public void setDisponibilite(boolean disponibilite) {
        this.disponibilite = disponibilite;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public String getLangue() {
        return langue;
    }

    public void setLangue(String langue) {
        this.langue = langue;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getIdGuide() {
        return idGuide;
    }

    public void setIdGuide(int idGuide) {
        this.idGuide = idGuide;
    }

    @Override
    public String toString() {
        return "GuideLocal{" +
                "idGuide=" + idGuide +
                ", nom='" + nom + '\'' +
                ", langue='" + langue + '\'' +
                ", experience=" + experience +
                ", contact='" + contact + '\'' +
                ", disponibilite=" + disponibilite +
                '}';
    }
}
