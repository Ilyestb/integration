package entities;

public class Reservation {

    private int idUtilisateur;
    private int idExcursion;
    private String dateReservation;


    public Reservation() {
    }

    public Reservation(int idUtilisateur, int idExcursion, String dateReservation) {
        this.idUtilisateur = idUtilisateur;
        this.idExcursion = idExcursion;
        this.dateReservation = dateReservation;
    }

    public int getIdUtilisateur() { return idUtilisateur; }
    public int getIdExcursion() { return idExcursion; }
    public String getDateReservation() { return dateReservation; }

}
