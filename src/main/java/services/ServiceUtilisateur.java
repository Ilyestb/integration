// services/ServiceUtilisateur.java
package services;

import entities.Utilisateur;
import utils.MyDatabase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceUtilisateur implements IServiceUtilisateur<Utilisateur> {

    private Connection connection;

    public ServiceUtilisateur() {
        connection = MyDatabase.getInstance().getConnection();
    }

    @Override
    public void ajouter(Utilisateur utilisateur) throws SQLException {
        String query = "INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, telephone, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, utilisateur.getNom());
            pst.setString(2, utilisateur.getPrenom());
            pst.setString(3, utilisateur.getEmail());
            pst.setString(4, utilisateur.getMotDePasse());
            pst.setString(5, utilisateur.getTelephone());
            pst.setString(6, utilisateur.getRole().toString());
            pst.executeUpdate();
            System.out.println("✅ Utilisateur ajouté avec succès");
        }
    }

    @Override
    public void modifier(Utilisateur utilisateur) throws SQLException {
        String query = "UPDATE utilisateur SET nom=?, prenom=?, email=?, mot_de_passe=?, telephone=?, role=? WHERE id_utilisateur=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, utilisateur.getNom());
            pst.setString(2, utilisateur.getPrenom());
            pst.setString(3, utilisateur.getEmail());
            pst.setString(4, utilisateur.getMotDePasse());
            pst.setString(5, utilisateur.getTelephone());
            pst.setString(6, utilisateur.getRole().toString());
            pst.setInt(7, utilisateur.getId());
            pst.executeUpdate();
            System.out.println("✅ Utilisateur modifié avec succès");
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String query = "DELETE FROM utilisateur WHERE id_utilisateur=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("✅ Utilisateur supprimé avec succès");
        }
    }

    @Override
    public List<Utilisateur> afficher() throws SQLException {
        List<Utilisateur> list = new ArrayList<>();
        String query = "SELECT * FROM utilisateur";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                list.add(extractUtilisateurFromResultSet(rs));
            }
        }
        return list;
    }

    @Override
    public Utilisateur getById(int id) throws SQLException {
        String query = "SELECT * FROM utilisateur WHERE id_utilisateur=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return extractUtilisateurFromResultSet(rs);
            }
        }
        return null;
    }

    public Utilisateur getByEmail(String email) throws SQLException {
        String query = "SELECT * FROM utilisateur WHERE email=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return extractUtilisateurFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération par email: " + e.getMessage());
            throw e;
        }
        return null;
    }

    public Utilisateur getByPhone(String telephone) throws SQLException {
        String query = "SELECT * FROM utilisateur WHERE telephone=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, telephone);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return extractUtilisateurFromResultSet(rs);
            }
        }
        return null;
    }

    public boolean emailExists(String email) throws SQLException {
        String query = "SELECT COUNT(*) FROM utilisateur WHERE email = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public boolean updatePassword(String email, String newPassword) throws SQLException {
        String query = "UPDATE utilisateur SET mot_de_passe=? WHERE email=?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, newPassword);
            pst.setString(2, email);
            int affected = pst.executeUpdate();
            return affected > 0;
        }
    }

    // Dans services/ServiceUtilisateur.java

    public Utilisateur login(String email, String motDePasse) throws SQLException {
        Utilisateur utilisateur = getByEmail(email);

        if (utilisateur != null) {
            System.out.println("🔍 Utilisateur trouvé: " + utilisateur.getEmail());
            System.out.println("🔍 Rôle dans la base: " + utilisateur.getRole());

            // Vérification du mot de passe
            if (utilisateur.getMotDePasse().equals(motDePasse)) {
                System.out.println("✅ Mot de passe correct");
                return utilisateur;
            } else {
                System.out.println("❌ Mot de passe incorrect");
            }
        } else {
            System.out.println("❌ Utilisateur non trouvé avec l'email: " + email);
        }

        return null;
    }

    // Méthode supplémentaire pour vérifier les credentials avec rôle
    public Utilisateur loginWithRole(String email, String motDePasse, String role) throws SQLException {
        Utilisateur utilisateur = getByEmail(email);

        if (utilisateur != null) {
            // Vérifier le mot de passe
            if (utilisateur.getMotDePasse().equals(motDePasse)) {
                // Vérifier le rôle
                String userRole = utilisateur.getRole().toString();
                if (userRole.equals(role)) {
                    System.out.println("✅ Authentification réussie avec rôle " + role);
                    return utilisateur;
                } else {
                    System.out.println("❌ Rôle incorrect. Attendu: " + role + ", Trouvé: " + userRole);
                    return null; // Rôle incorrect
                }
            }
        }
        return null;
    }

    public void inscrire(Utilisateur utilisateur) throws SQLException {
        ajouter(utilisateur);
    }

    private Utilisateur extractUtilisateurFromResultSet(ResultSet rs) throws SQLException {
        Utilisateur utilisateur = new Utilisateur();

        // CORRECTION: Utiliser id_utilisateur au lieu de id
        utilisateur.setId(rs.getInt("id_utilisateur"));  // Changé ici
        utilisateur.setNom(rs.getString("nom"));
        utilisateur.setPrenom(rs.getString("prenom"));
        utilisateur.setEmail(rs.getString("email"));
        utilisateur.setMotDePasse(rs.getString("mot_de_passe"));
        utilisateur.setTelephone(rs.getString("telephone"));

        String roleStr = rs.getString("role");
        if (roleStr != null) {
            try {
                utilisateur.setRole(Utilisateur.Role.valueOf(roleStr));
            } catch (IllegalArgumentException e) {
                utilisateur.setRole(Utilisateur.Role.client);
            }
        } else {
            utilisateur.setRole(Utilisateur.Role.client);
        }

        return utilisateur;
    }


}