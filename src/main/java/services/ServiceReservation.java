package services;

import entities.Reservation;
import utils.MyDatabase;

import java.sql.*;

public class ServiceReservation {

    private Connection connection;

    public ServiceReservation() {
        connection = MyDatabase.getInstance().getConnection();
    }

    // ✅ Même nom : ajouter
    // ✅ retourne id_reservation
    public int ajouter(Reservation r) throws SQLException {

        String sql = "INSERT INTO reservation " +
                "(id_utilisateur, id_excursion, date_reservation, statut) " +
                "VALUES (?, ?, ?, ?)";

        PreparedStatement pst = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pst.setInt(1, r.getIdUtilisateur());
        pst.setInt(2, r.getIdExcursion());
        pst.setString(3, r.getDateReservation());
        pst.setString(4, "PENDING");

        pst.executeUpdate();

        ResultSet rs = pst.getGeneratedKeys();
        if (rs.next()) return rs.getInt(1);

        throw new SQLException("Impossible de récupérer l'id de la réservation");
    }

    public void confirmer(int idReservation) throws SQLException {
        String sql = "UPDATE reservation SET statut='CONFIRMED' WHERE id_reservation=?";
        PreparedStatement pst = connection.prepareStatement(sql);
        pst.setInt(1, idReservation);
        pst.executeUpdate();
    }

    public void supprimerParId(int idReservation) throws SQLException {
        String sql = "DELETE FROM reservation WHERE id_reservation=?";
        PreparedStatement pst = connection.prepareStatement(sql);
        pst.setInt(1, idReservation);
        pst.executeUpdate();
    }
}