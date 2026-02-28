package services;

import entities.ReponseReclamation;
import utils.MyDatabase;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ServiceReponseReclamation {

    private Connection connection;

    public ServiceReponseReclamation() {
        connection = MyDatabase.getInstance().getConnection();
    }

    public void ajouter(ReponseReclamation reponse) throws SQLException {
        String query = "INSERT INTO reponse_reclamation (id_reclamation, id_utilisateur, contenu, date_reponse, est_admin) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, reponse.getId_reclamation());
            pst.setInt(2, reponse.getId_utilisateur());
            pst.setString(3, reponse.getContenu());
            pst.setTimestamp(4, Timestamp.valueOf(reponse.getDateReponse()));
            pst.setBoolean(5, reponse.getEstAdmin());
            pst.executeUpdate();
            System.out.println("✅ Réponse ajoutée avec succès");
        }
    }

    public List<ReponseReclamation> getByReclamationId(int idReclamation) throws SQLException {
        List<ReponseReclamation> list = new ArrayList<>();
        String query = "SELECT * FROM reponse_reclamation WHERE id_reclamation = ? ORDER BY date_reponse ASC";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, idReclamation);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                list.add(extractReponseFromResultSet(rs));
            }
        }
        return list;
    }

    public void updateReclamationStatut(int idReclamation, String nouveauStatut) throws SQLException {
        String query = "UPDATE reclamation SET statut = ? WHERE id_reclamation = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, nouveauStatut);
            pst.setInt(2, idReclamation);
            pst.executeUpdate();
            System.out.println("✅ Statut de la réclamation mis à jour");
        }
    }

    private ReponseReclamation extractReponseFromResultSet(ResultSet rs) throws SQLException {
        ReponseReclamation reponse = new ReponseReclamation();
        reponse.setId_reponse(rs.getInt("id_reponse"));
        reponse.setId_reclamation(rs.getInt("id_reclamation"));
        reponse.setId_utilisateur(rs.getInt("id_utilisateur"));
        reponse.setContenu(rs.getString("contenu"));
        reponse.setDateReponse(rs.getTimestamp("date_reponse").toLocalDateTime());
        reponse.setEstAdmin(rs.getBoolean("est_admin"));
        return reponse;
    }
}