package services;

import entities.ForumPost;
import utils.MyDatabase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceForumPost implements IserviceForum<ForumPost> {

    private Connection cnx;

    public ServiceForumPost() {
        cnx = MyDatabase.getInstance().getConnection();
    }

    @Override
    public void ajouterForumPost(ForumPost post) {
        String requete = "INSERT INTO forum_post (titre, contenu, categorie, id_utilisateur, date_creation, likes) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setString(1, post.getTitre());
            ps.setString(2, post.getContenu());
            ps.setString(3, post.getCategorie());
            ps.setInt(4, post.getId_utilisateur());
            ps.setTimestamp(5, post.getDate_creation());
            ps.setInt(6, post.getLikes());

            ps.executeUpdate();
            System.out.println("Post ajouté avec succès!");
        } catch (SQLException ex) {
            System.err.println("Erreur lors de l'ajout du post: " + ex.getMessage());
        }
    }

    @Override
    public void modifierForumPost(ForumPost post) {
        String requete = "UPDATE forum_post SET titre = ?, contenu = ?, categorie = ? WHERE id_post = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setString(1, post.getTitre());
            ps.setString(2, post.getContenu());
            ps.setString(3, post.getCategorie());
            ps.setInt(4, post.getId_post());

            ps.executeUpdate();
            System.out.println("Post modifié avec succès!");
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la modification: " + ex.getMessage());
        }
    }

    @Override
    public void supprimerForumPost(int id) {
        String requete = "DELETE FROM forum_post WHERE id_post = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Post supprimé avec succès!");
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la suppression: " + ex.getMessage());
        }
    }

    @Override
    public List<ForumPost> afficherForumPosts() {
        List<ForumPost> posts = new ArrayList<>();
        String requete = "SELECT * FROM forum_post ORDER BY date_creation DESC";

        try {
            Statement st = cnx.createStatement();
            ResultSet rs = st.executeQuery(requete);

            while (rs.next()) {
                ForumPost post = new ForumPost(
                        rs.getInt("id_post"),
                        rs.getString("titre"),
                        rs.getString("contenu"),
                        rs.getString("categorie"),
                        rs.getInt("id_utilisateur"),
                        rs.getTimestamp("date_creation"),
                        rs.getInt("likes")
                );
                posts.add(post);
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération des posts: " + ex.getMessage());
        }

        return posts;
    }

    @Override
    public ForumPost getById(int id) {
        String requete = "SELECT * FROM forum_post WHERE id_post = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                ForumPost post = new ForumPost(
                        rs.getInt("id_post"),
                        rs.getString("titre"),
                        rs.getString("contenu"),
                        rs.getString("categorie"),
                        rs.getInt("id_utilisateur"),
                        rs.getTimestamp("date_creation"),
                        rs.getInt("likes")
                );
                return post;
            }
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }
        return null;
    }

    public static class Main {
        public static void main(String[] args) {
            System.out.println("Forum Application Started");
        }
    }
}