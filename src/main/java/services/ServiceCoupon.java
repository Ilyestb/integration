package services;

import entities.Coupon;
import utils.MyDatabase;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServiceCoupon {

    private final Connection connection = MyDatabase.getInstance().getConnection();

    // ───────────────── AJOUTER ─────────────────
    public void ajouter(Coupon c) throws SQLException {
        String req = "INSERT INTO coupon (code, description, pourcentage, date_debut, date_fin, nb_utilisation, max_utilisation, statut) VALUES (?,?,?,?,?,0,?,?)";

        try (PreparedStatement ps = connection.prepareStatement(req)) {
            ps.setString(1, c.getCode().toUpperCase().trim());
            ps.setString(2, c.getDescription());
            ps.setDouble(3, c.getPourcentage());
            ps.setDate(4, Date.valueOf(c.getDateDebut()));
            ps.setDate(5, Date.valueOf(c.getDateFin()));
            ps.setInt(6, c.getMaxUtilisation());
            ps.setString(7, c.getStatut());
            ps.executeUpdate();
        }
    }

    // ───────────────── MODIFIER ─────────────────
    public void modifier(Coupon c) throws SQLException {
        String req = "UPDATE coupon SET code=?, description=?, pourcentage=?, date_debut=?, date_fin=?, max_utilisation=?, statut=? WHERE id_coupon=?";

        try (PreparedStatement ps = connection.prepareStatement(req)) {
            ps.setString(1, c.getCode().toUpperCase().trim());
            ps.setString(2, c.getDescription());
            ps.setDouble(3, c.getPourcentage());
            ps.setDate(4, Date.valueOf(c.getDateDebut()));
            ps.setDate(5, Date.valueOf(c.getDateFin()));
            ps.setInt(6, c.getMaxUtilisation());
            ps.setString(7, c.getStatut());
            ps.setInt(8, c.getIdCoupon());
            ps.executeUpdate();
        }
    }

    // ───────────────── SUPPRIMER ─────────────────
    public void supprimer(int id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM coupon WHERE id_coupon=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ───────────────── LISTER ─────────────────
    public List<Coupon> getAll() throws SQLException {
        List<Coupon> list = new ArrayList<>();

        String sql = "SELECT * FROM coupon ORDER BY id_coupon DESC";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    // ───────────────── UTILISÉ PAR LE DASHBOARD CLIENT ─────────────────
    public Coupon trouverParCode(String code) {

        String sql = "SELECT * FROM coupon WHERE code=? AND statut='active'";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, code.toUpperCase().trim());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return map(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ───────────────── VALIDATION COMPLÈTE ─────────────────
    public Coupon validerCode(String code, String[] message) throws SQLException {

        Coupon c = trouverParCode(code);

        if (c == null) {
            message[0] = "❌ Code invalide ou inactif.";
            return null;
        }

        LocalDate today = LocalDate.now();

        if (today.isBefore(c.getDateDebut())) {
            message[0] = "❌ Coupon pas encore actif.";
            return null;
        }

        if (today.isAfter(c.getDateFin())) {
            message[0] = "❌ Coupon expiré.";
            return null;
        }

        if (c.getNbUtilisation() >= c.getMaxUtilisation()) {
            message[0] = "❌ Limite d'utilisation atteinte.";
            return null;
        }

        message[0] = "✅ Réduction de " + (int) c.getPourcentage() + "% appliquée";
        return c;
    }

    // ───────────────── INCRÉMENT UTILISATION ─────────────────
    public void incrementerUtilisation(int idCoupon) throws SQLException {
        String sql = "UPDATE coupon SET nb_utilisation = nb_utilisation + 1 WHERE id_coupon=?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCoupon);
            ps.executeUpdate();
        }
    }

    // ───────────────── MAPPING RESULTSET → COUPON ─────────────────
    private Coupon map(ResultSet rs) throws SQLException {

        Coupon c = new Coupon();

        c.setIdCoupon(rs.getInt("id_coupon"));
        c.setCode(rs.getString("code"));
        c.setDescription(rs.getString("description"));
        c.setPourcentage(rs.getDouble("pourcentage"));
        c.setDateDebut(rs.getDate("date_debut").toLocalDate());
        c.setDateFin(rs.getDate("date_fin").toLocalDate());
        c.setNbUtilisation(rs.getInt("nb_utilisation"));
        c.setMaxUtilisation(rs.getInt("max_utilisation"));
        c.setStatut(rs.getString("statut"));

        return c;
    }
}
