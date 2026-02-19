package services;

import entities.Promotion;
import utils.MyDatabase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicePromotion {

    private Connection connection = MyDatabase.getInstance().getConnection();

    // ======================================================
    // 1. AJOUTER UNE PROMOTION (Create)
    // ======================================================
    public void ajouter(Promotion p) throws SQLException {
        String req = "INSERT INTO promotion (id_offre, code_promo, pourcentage_reduction, " +
                "condition_specifique, date_debut, date_fin, statut) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(req)) {
            ps.setInt(1, p.getIdOffre());
            ps.setString(2, p.getCodePromo());
            ps.setInt(3, p.getPourcentageReduction());
            ps.setString(4, p.getConditionSpecifique());
            ps.setDate(5, p.getDateDebut());
            ps.setDate(6, p.getDateFin());
            ps.setString(7, p.getStatut());
            ps.executeUpdate();
            System.out.println("✅ Promotion '" + p.getCodePromo() + "' ajoutée avec succès !");
        }
    }

    // ======================================================
    // 2. SUPPRIMER UNE PROMOTION (Delete)
    // ======================================================
    public void supprimer(int idOffre, String codePromo) throws SQLException {
        String req = "DELETE FROM promotion WHERE id_offre = ? AND code_promo = ?";
        try (PreparedStatement ps = connection.prepareStatement(req)) {
            ps.setInt(1, idOffre);
            ps.setString(2, codePromo);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Promotion supprimée.");
            } else {
                System.out.println("⚠️ Aucune promotion trouvée avec ce code pour cette offre.");
            }
        }
    }

    // ======================================================
    // 3. MODIFIER UNE PROMOTION (Update)
    // ======================================================
    public void modifier(Promotion p, String ancienCode) throws SQLException {
        String req = "UPDATE promotion SET code_promo=?, pourcentage_reduction=?, " +
                "condition_specifique=?, date_debut=?, date_fin=?, statut=? " +
                "WHERE id_offre=? AND code_promo=?";
        try (PreparedStatement ps = connection.prepareStatement(req)) {
            ps.setString(1, p.getCodePromo());
            ps.setInt(2, p.getPourcentageReduction());
            ps.setString(3, p.getConditionSpecifique());
            ps.setDate(4, p.getDateDebut());
            ps.setDate(5, p.getDateFin());
            ps.setString(6, p.getStatut());
            ps.setInt(7, p.getIdOffre());
            ps.setString(8, ancienCode);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Promotion mise à jour avec succès.");
            } else {
                System.out.println("⚠️ Aucune promotion trouvée pour modifier.");
            }
        }
    }

    // ======================================================
    // 4. RÉCUPÉRER TOUTES LES PROMOTIONS (Read)
    // ======================================================
    public List<Promotion> listerToutes() throws SQLException {
        List<Promotion> liste = new ArrayList<>();
        String req = "SELECT * FROM promotion";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(req)) {
            while (rs.next()) {
                Promotion p = new Promotion(
                        rs.getInt("id_offre"),
                        rs.getString("code_promo"),
                        rs.getInt("pourcentage_reduction"),
                        rs.getString("condition_specifique"),
                        rs.getDate("date_debut"),
                        rs.getDate("date_fin"),
                        rs.getString("statut")
                );
                liste.add(p);
            }
        }
        return liste;
    }
}
