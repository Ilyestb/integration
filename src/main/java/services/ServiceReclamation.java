package services;

import entities.Reclamation;
import entities.Utilisateur;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import utils.MyDatabase;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceReclamation implements IServiceUtilisateur<Reclamation> {

    private final Connection connection;
    private final ServiceUtilisateur serviceUtilisateur;

    public ServiceReclamation() {
        connection = MyDatabase.getInstance().getConnection();
        serviceUtilisateur = new ServiceUtilisateur();
    }

    @Override
    public void ajouter(Reclamation reclamation) throws SQLException {
        String query = "INSERT INTO reclamation (sujet, type, description, date_reclamation, statut, id_utilisateur) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, reclamation.getSujet());
            pst.setString(2, reclamation.getType().name());
            pst.setString(3, reclamation.getDescription());
            pst.setTimestamp(4, Timestamp.valueOf(reclamation.getDate_reclamation()));
            pst.setString(5, reclamation.getStatut().name());
            pst.setInt(6, reclamation.getId_utilisateur());
            pst.executeUpdate();
            System.out.println("✅ Réclamation ajoutée avec succès");
        }
    }

    @Override
    public void modifier(Reclamation reclamation) throws SQLException {
        String query = "UPDATE reclamation SET sujet=?, type=?, description=?, statut=? WHERE id_reclamation=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, reclamation.getSujet());
            pst.setString(2, reclamation.getType().name());
            pst.setString(3, reclamation.getDescription());
            pst.setString(4, reclamation.getStatut().name());
            pst.setInt(5, reclamation.getId_reclamation());
            pst.executeUpdate();
            System.out.println("✅ Réclamation modifiée avec succès");
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String query = "DELETE FROM reclamation WHERE id_reclamation=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("✅ Réclamation supprimée avec succès");
        }
    }

    @Override
    public List<Reclamation> afficher() throws SQLException {
        List<Reclamation> list = new ArrayList<>();
        String query = "SELECT * FROM reclamation ORDER BY date_reclamation DESC";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                list.add(extractReclamationFromResultSet(rs));
            }
        }
        return list;
    }

    @Override
    public Reclamation getById(int id) throws SQLException {
        String query = "SELECT * FROM reclamation WHERE id_reclamation=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return extractReclamationFromResultSet(rs);
            }
        }
        return null;
    }

    public List<Reclamation> getByUtilisateurId(int utilisateurId) throws SQLException {
        List<Reclamation> list = new ArrayList<>();
        String query = "SELECT * FROM reclamation WHERE id_utilisateur=? ORDER BY date_reclamation DESC";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, utilisateurId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                list.add(extractReclamationFromResultSet(rs));
            }
        }
        return list;
    }

    private Reclamation extractReclamationFromResultSet(ResultSet rs) throws SQLException {
        Reclamation reclamation = new Reclamation();

        reclamation.setId_reclamation(rs.getInt("id_reclamation"));
        reclamation.setSujet(rs.getString("sujet"));

        String typeStr = rs.getString("type");
        if (typeStr != null) reclamation.setType(Reclamation.TypeReclamation.valueOf(typeStr));

        reclamation.setDescription(rs.getString("description"));
        reclamation.setDate_reclamation(rs.getTimestamp("date_reclamation").toLocalDateTime());

        String statutStr = rs.getString("statut");
        if (statutStr != null) reclamation.setStatut(Reclamation.StatutReclamation.valueOf(statutStr));

        reclamation.setId_utilisateur(rs.getInt("id_utilisateur"));

        // ✅ NOUVEAU : lire réponse admin + date réponse
        reclamation.setReponse_admin(rs.getString("reponse_admin"));
        Timestamp tsRep = rs.getTimestamp("date_reponse");
        if (tsRep != null) reclamation.setDate_reponse(tsRep.toLocalDateTime());

        // Charger utilisateur
        try {
            Utilisateur utilisateur = serviceUtilisateur.getById(reclamation.getId_utilisateur());
            reclamation.setUtilisateur(utilisateur);
        } catch (Exception e) {
            System.err.println("⚠️ Impossible de charger l'utilisateur: " + e.getMessage());
        }

        return reclamation;
    }

    public int countByUtilisateurId(int utilisateurId) throws SQLException {
        String query = "SELECT COUNT(*) FROM reclamation WHERE id_utilisateur=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, utilisateurId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public void updateStatut(int id, Reclamation.StatutReclamation statut) throws SQLException {
        String query = "UPDATE reclamation SET statut=? WHERE id_reclamation=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, statut.name());
            pst.setInt(2, id);
            pst.executeUpdate();
        }
    }

    // ✅ BACKOFFICE: répondre à une réclamation (stocké dans reclamation)
    public void repondre(int idReclamation, String reponse, Reclamation.StatutReclamation statut) throws SQLException {
        String sql = "UPDATE reclamation SET reponse_admin=?, date_reponse=NOW(), statut=? WHERE id_reclamation=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, reponse);
            ps.setString(2, statut.name());
            ps.setInt(3, idReclamation);
            ps.executeUpdate();
        }
    }

    public List<Reclamation> getAll() throws SQLException {
        List<Reclamation> list = new ArrayList<>();
        String sql = "SELECT * FROM reclamation ORDER BY date_reclamation DESC";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(extractReclamationFromResultSet(rs));
        }
        return list;
    }

    public void loadPage(String fxmlPath, String title, Node sourceNode) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        Stage stage = (Stage) sourceNode.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
        stage.show();
    }
}