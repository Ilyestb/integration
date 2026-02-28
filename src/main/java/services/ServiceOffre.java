package services;

import entities.Offre;
import utils.MyDatabase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceOffre {

    private Connection connection = MyDatabase.getInstance().getConnection();

    // ── Ajouter ───────────────────────────────────────────────
    public void ajouter(Offre o) throws SQLException {
        String req = "INSERT INTO offre(titre, description, type_offre, prix, date_debut, date_fin, statut, places_disponibles, image) VALUES (?,?,?,?,?,?,?,?,?)";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setString(1, o.getTitre());
        ps.setString(2, o.getDescription());
        ps.setString(3, o.getTypeOffre());
        ps.setDouble(4, o.getPrix());
        ps.setDate(5, o.getDateDebut());
        ps.setDate(6, o.getDateFin());
        ps.setString(7, o.getStatut());
        ps.setInt(8, o.getPlacesDisponibles());
        ps.setString(9, o.getImage());
        ps.executeUpdate();
    }

    // ── Modifier ──────────────────────────────────────────────
    public void modifier(Offre o) throws SQLException {
        String req = "UPDATE offre SET titre=?, description=?, type_offre=?, prix=?, date_debut=?, date_fin=?, statut=?, places_disponibles=?, image=? WHERE id_offre=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setString(1, o.getTitre());
        ps.setString(2, o.getDescription());
        ps.setString(3, o.getTypeOffre());
        ps.setDouble(4, o.getPrix());
        ps.setDate(5, o.getDateDebut());
        ps.setDate(6, o.getDateFin());
        ps.setString(7, o.getStatut());
        ps.setInt(8, o.getPlacesDisponibles());
        ps.setString(9, o.getImage());
        ps.setInt(10, o.getIdOffre());
        ps.executeUpdate();
    }

    // ── Supprimer ─────────────────────────────────────────────
    public void supprimer(int id) throws SQLException {
        String req = "DELETE FROM offre WHERE id_offre=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setInt(1, id);
        ps.executeUpdate();
    }

    // ── Récupérer toutes les offres ───────────────────────────
    public List<Offre> getAllOffres() throws SQLException {
        List<Offre> list = new ArrayList<>();
        String req = "SELECT * FROM offre";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(req);
        while (rs.next()) {
            list.add(new Offre(
                    rs.getInt("id_offre"),
                    rs.getString("titre"),
                    rs.getString("description"),
                    rs.getString("type_offre"),
                    rs.getDouble("prix"),
                    rs.getDate("date_debut"),
                    rs.getDate("date_fin"),
                    rs.getString("statut"),
                    rs.getInt("places_disponibles"),
                    rs.getString("image")
            ));
        }
        return list;
    }

    // ── Récupérer une offre par ID ────────────────────────────
    public Offre getById(int id) throws SQLException {
        String req = "SELECT * FROM offre WHERE id_offre=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return new Offre(
                    rs.getInt("id_offre"),
                    rs.getString("titre"),
                    rs.getString("description"),
                    rs.getString("type_offre"),
                    rs.getDouble("prix"),
                    rs.getDate("date_debut"),
                    rs.getDate("date_fin"),
                    rs.getString("statut"),
                    rs.getInt("places_disponibles"),
                    rs.getString("image")
            );
        }
        return null;
    }

    // ── Recherche par titre ───────────────────────────────────
    public List<Offre> rechercherParTitre(String mot) throws SQLException {
        List<Offre> list = new ArrayList<>();
        String req = "SELECT * FROM offre WHERE titre LIKE ?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setString(1, "%" + mot + "%");
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(new Offre(
                    rs.getInt("id_offre"),
                    rs.getString("titre"),
                    rs.getString("description"),
                    rs.getString("type_offre"),
                    rs.getDouble("prix"),
                    rs.getDate("date_debut"),
                    rs.getDate("date_fin"),
                    rs.getString("statut"),
                    rs.getInt("places_disponibles"),
                    rs.getString("image")
            ));
        }
        return list;
    }

    // ── Compter les offres actives ────────────────────────────
    public int countActives() throws SQLException {
        String req = "SELECT COUNT(*) FROM offre WHERE statut='active'";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(req);
        if (rs.next()) return rs.getInt(1);
        return 0;
    }
}