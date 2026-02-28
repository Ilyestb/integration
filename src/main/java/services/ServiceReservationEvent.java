package services;

import entities.ReservationEvent;
import utils.MyDatabase;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServiceReservationEvent {

    private final Connection cnx;

    public ServiceReservationEvent() {
        cnx = MyDatabase.getInstance().getConnection();
    }

    // ─────────────────────────────────────────────
    // ✅ Ajouter une réservation
    // ─────────────────────────────────────────────
    public void ajouter(ReservationEvent r) throws SQLException {

        String sql = "INSERT INTO reservation_event " +
                "(id_event, titre_event, date_reservation, statut) " +
                "VALUES (?, ?, ?, ?)";

        PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        ps.setInt(1, r.getIdEvent());
        ps.setString(2, r.getTitreEvent());
        ps.setDate(3, r.getDateReservation());
        ps.setString(4, r.getStatut());

        ps.executeUpdate();

        // récupérer id généré automatiquement
        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) {
            r.setIdReservation(rs.getInt(1));
        }

        rs.close();
        ps.close();
    }

    // ─────────────────────────────────────────────
    // ✅ Réserver rapidement un événement
    // ─────────────────────────────────────────────
    public ReservationEvent reserver(int idEvent, String titreEvent) throws SQLException {

        ReservationEvent r = new ReservationEvent(
                idEvent,
                titreEvent,
                Date.valueOf(LocalDate.now()),
                "confirmée"
        );

        ajouter(r);

        return r;
    }

    // ─────────────────────────────────────────────
    // ✅ Récupérer toutes les réservations
    // ─────────────────────────────────────────────
    public List<ReservationEvent> getAllReservations() throws SQLException {

        List<ReservationEvent> list = new ArrayList<>();

        String sql = "SELECT * FROM reservation_event ORDER BY date_reservation DESC";

        Statement st = cnx.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {

            ReservationEvent r = new ReservationEvent(
                    rs.getInt("id_reservation"),
                    rs.getInt("id_event"),
                    rs.getString("titre_event"),
                    rs.getDate("date_reservation"),
                    rs.getString("statut")
            );

            list.add(r);
        }

        rs.close();
        st.close();

        return list;
    }

    // ─────────────────────────────────────────────
    // ✅ Récupérer par événement
    // ─────────────────────────────────────────────
    public List<ReservationEvent> getByEvent(int idEvent) throws SQLException {

        List<ReservationEvent> list = new ArrayList<>();

        String sql = "SELECT * FROM reservation_event WHERE id_event = ?";

        PreparedStatement ps = cnx.prepareStatement(sql);
        ps.setInt(1, idEvent);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            ReservationEvent r = new ReservationEvent(
                    rs.getInt("id_reservation"),
                    rs.getInt("id_event"),
                    rs.getString("titre_event"),
                    rs.getDate("date_reservation"),
                    rs.getString("statut")
            );

            list.add(r);
        }

        rs.close();
        ps.close();

        return list;
    }

    // ─────────────────────────────────────────────
    // ✅ Supprimer réservation
    // ─────────────────────────────────────────────
    public void supprimer(int idReservation) throws SQLException {

        String sql = "DELETE FROM reservation_event WHERE id_reservation = ?";

        PreparedStatement ps = cnx.prepareStatement(sql);
        ps.setInt(1, idReservation);
        ps.executeUpdate();
        ps.close();
    }

    // ─────────────────────────────────────────────
    // ✅ Compter réservations d'un événement
    // ─────────────────────────────────────────────
    public int countByEvent(int idEvent) throws SQLException {

        String sql = "SELECT COUNT(*) FROM reservation_event WHERE id_event = ?";

        PreparedStatement ps = cnx.prepareStatement(sql);
        ps.setInt(1, idEvent);

        ResultSet rs = ps.executeQuery();

        int count = 0;
        if (rs.next()) {
            count = rs.getInt(1);
        }

        rs.close();
        ps.close();

        return count;
    }
}