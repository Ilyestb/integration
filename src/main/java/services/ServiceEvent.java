package services;

import entities.Event;
import utils.MyDatabase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceEvent {

    private Connection connection = MyDatabase.getInstance().getConnection();

    public void ajouter(Event e) throws SQLException {
        String req = "INSERT INTO event(titre, description, lieu, date_event, date_fin, capacite, prix, statut, image) VALUES (?,?,?,?,?,?,?,?,?)";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setString(1, e.getTitre());
        ps.setString(2, e.getDescription());
        ps.setString(3, e.getLieu());
        ps.setDate(4, e.getDateEvent());
        ps.setDate(5, e.getDateFin());
        ps.setInt(6, e.getCapacite());
        ps.setDouble(7, e.getPrix());
        ps.setString(8, e.getStatut());
        ps.setString(9, e.getImage());
        ps.executeUpdate();
    }

    public void modifier(Event e) throws SQLException {
        String req = "UPDATE event SET titre=?, description=?, lieu=?, date_event=?, date_fin=?, capacite=?, prix=?, statut=?, image=? WHERE id_event=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setString(1, e.getTitre());
        ps.setString(2, e.getDescription());
        ps.setString(3, e.getLieu());
        ps.setDate(4, e.getDateEvent());
        ps.setDate(5, e.getDateFin());
        ps.setInt(6, e.getCapacite());
        ps.setDouble(7, e.getPrix());
        ps.setString(8, e.getStatut());
        ps.setString(9, e.getImage());
        ps.setInt(10, e.getIdEvent());
        ps.executeUpdate();
    }

    public void supprimer(int id) throws SQLException {
        String req = "DELETE FROM event WHERE id_event=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setInt(1, id);
        ps.executeUpdate();
    }

    public List<Event> getAllEvents() throws SQLException {
        List<Event> list = new ArrayList<>();
        String req = "SELECT * FROM event";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(req);
        while (rs.next()) {
            list.add(new Event(
                    rs.getInt("id_event"),
                    rs.getString("titre"),
                    rs.getString("description"),
                    rs.getString("lieu"),
                    rs.getDate("date_event"),
                    rs.getDate("date_fin"),
                    rs.getInt("capacite"),
                    rs.getDouble("prix"),
                    rs.getString("statut"),
                    rs.getString("image")
            ));
        }
        return list;
    }
}
