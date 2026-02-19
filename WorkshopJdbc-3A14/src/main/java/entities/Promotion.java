package entities;
import java.sql.Date;

public class Promotion {
    private int idOffre, pourcentageReduction;
    private String codePromo, conditionSpecifique, statut;
    private Date dateDebut, dateFin;

    public Promotion(int idO, String code, int red, String cond, Date d1, Date d2, String s) {
        this.idOffre = idO; this.codePromo = code; this.pourcentageReduction = red;
        this.conditionSpecifique = cond; this.dateDebut = d1; this.dateFin = d2; this.statut = s;
    }
    // Getters
    public int getIdOffre() { return idOffre; }
    public String getCodePromo() { return codePromo; }
    public int getPourcentageReduction() { return pourcentageReduction; }
    public String getConditionSpecifique() { return conditionSpecifique; }
    public Date getDateDebut() { return dateDebut; }
    public Date getDateFin() { return dateFin; }
    public String getStatut() { return statut; }

    public void setIdPromo(int idPromo) {
    }
}