package services;

import utils.MyDatabase;

import java.sql.*;

public class ServiceUtilisateurForum {

    private Connection cnx;

    public ServiceUtilisateurForum() {
        cnx = MyDatabase.getInstance().getConnection();
    }

    public String getUserEmailById(int userId) {
        String requete = "SELECT email FROM utilisateur WHERE id = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("email");
            }
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }
        return null;
    }
}