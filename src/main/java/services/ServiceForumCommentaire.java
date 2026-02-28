package services;

import entities.ForumCommentaire;
import utils.MyDatabase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceForumCommentaire implements IserviceForum<ForumCommentaire> {

    private Connection cnx;

    public ServiceForumCommentaire() {
        cnx = MyDatabase.getInstance().getConnection();
    }

    public void ajouterForumCommentaire(ForumCommentaire commentaire) {
        String requete = "INSERT INTO forum_commentaire (id_post, id_utilisateur, contenu, date_envoi, likes) " +
                "VALUES (?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setInt(1, commentaire.getId_post());
            ps.setInt(2, commentaire.getId_utilisateur());
            ps.setString(3, commentaire.getContenu());
            ps.setTimestamp(4, commentaire.getDate_envoi());
            ps.setInt(5, commentaire.getLikes());

            ps.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }
    }

    public void modifierForumCommentaire(ForumCommentaire commentaire) {
        String requete = "UPDATE forum_commentaire SET contenu = ?, likes = ? WHERE id_commentaire = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setString(1, commentaire.getContenu());
            ps.setInt(2, commentaire.getLikes());
            ps.setInt(3, commentaire.getId_commentaire());

            ps.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }
    }

    public void supprimerForumCommentaire(int id) {
        String requete = "DELETE FROM forum_commentaire WHERE id_commentaire = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }
    }


    public List<ForumCommentaire> afficherCommentaires() {
        List<ForumCommentaire> commentaires = new ArrayList<>();
        String requete = "SELECT * FROM forum_commentaire ORDER BY date_envoi DESC";

        try {
            Statement st = cnx.createStatement();
            ResultSet rs = st.executeQuery(requete);

            while (rs.next()) {
                ForumCommentaire commentaire = new ForumCommentaire(
                        rs.getInt("id_commentaire"),
                        rs.getInt("id_post"),
                        rs.getInt("id_utilisateur"),
                        rs.getString("contenu"),
                        rs.getTimestamp("date_envoi"),
                        rs.getInt("likes")
                );
                commentaires.add(commentaire);
            }
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }

        return commentaires;
    }

    @Override
    public void ajouterForumPost(ForumCommentaire forumCommentaire) {

    }

    @Override
    public void modifierForumPost(ForumCommentaire forumCommentaire) {

    }

    @Override
    public void supprimerForumPost(int id) {

    }

    @Override
    public List<ForumCommentaire> afficherForumPosts() {
        return List.of();
    }

    @Override
    public ForumCommentaire getById(int id) {
        String requete = "SELECT * FROM forum_commentaire WHERE id_commentaire = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new ForumCommentaire(
                        rs.getInt("id_commentaire"),
                        rs.getInt("id_post"),
                        rs.getInt("id_utilisateur"),
                        rs.getString("contenu"),
                        rs.getTimestamp("date_envoi"),
                        rs.getInt("likes")
                );
            }
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }
        return null;
    }

    public List<ForumCommentaire> getCommentairesByPost(int postId) {
        List<ForumCommentaire> commentaires = new ArrayList<>();
        String requete = "SELECT * FROM forum_commentaire WHERE id_post = ? ORDER BY date_envoi ASC";

        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ForumCommentaire commentaire = new ForumCommentaire(
                        rs.getInt("id_commentaire"),
                        rs.getInt("id_post"),
                        rs.getInt("id_utilisateur"),
                        rs.getString("contenu"),
                        rs.getTimestamp("date_envoi"),
                        rs.getInt("likes")
                );
                commentaires.add(commentaire);
            }
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }

        return commentaires;
    }
}