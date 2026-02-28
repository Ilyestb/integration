package services;

import entities.MessagePrive;
import utils.MyDatabase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceMessagePrive implements IserviceForum<MessagePrive> {

    private Connection cnx;

    public ServiceMessagePrive() {
        cnx = MyDatabase.getInstance().getConnection();
    }

    public void ajouterMessage(MessagePrive message) {
        String requete = "INSERT INTO messagerie_privee (sender_email, receiver_email, contenu, date_envoi, lu) " +
                "VALUES (?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setString(1, message.getSender_email());
            ps.setString(2, message.getReceiver_email());
            ps.setString(3, message.getContenu());
            ps.setTimestamp(4, message.getDate_envoi());
            ps.setBoolean(5, message.isLu());

            ps.executeUpdate();
            System.out.println("Message envoyé avec succès!");
        } catch (SQLException ex) {
            System.err.println("Erreur lors de l'envoi du message: " + ex.getMessage());
        }
    }

    public void modifierMessage(MessagePrive message) {
        String requete = "UPDATE messagerie_privee SET contenu = ?, lu = ? WHERE id_message = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setString(1, message.getContenu());
            ps.setBoolean(2, message.isLu());
            ps.setInt(3, message.getId_message());

            ps.executeUpdate();
            System.out.println("Message modifié avec succès!");
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la modification: " + ex.getMessage());
        }
    }

    public void supprimerMessage(int id) {
        String requete = "DELETE FROM messagerie_privee WHERE id_message = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Message supprimé avec succès!");
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la suppression: " + ex.getMessage());
        }
    }

    public List<MessagePrive> afficherMessages() {
        List<MessagePrive> messages = new ArrayList<>();
        String requete = "SELECT * FROM messagerie_privee ORDER BY date_envoi DESC";

        try {
            Statement st = cnx.createStatement();
            ResultSet rs = st.executeQuery(requete);

            while (rs.next()) {
                MessagePrive message = new MessagePrive(
                        rs.getInt("id_message"),
                        rs.getString("sender_email"),
                        rs.getString("receiver_email"),
                        rs.getString("contenu"),
                        rs.getTimestamp("date_envoi"),
                        rs.getBoolean("lu")
                );
                messages.add(message);
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération des messages: " + ex.getMessage());
        }

        return messages;
    }

    // Méthodes spécifiques
    public List<MessagePrive> getMessagesByReceiver(String receiverEmail) {
        List<MessagePrive> messages = new ArrayList<>();
        String requete = "SELECT * FROM messagerie_privee WHERE receiver_email = ? ORDER BY date_envoi DESC";

        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setString(1, receiverEmail);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                MessagePrive message = new MessagePrive(
                        rs.getInt("id_message"),
                        rs.getString("sender_email"),
                        rs.getString("receiver_email"),
                        rs.getString("contenu"),
                        rs.getTimestamp("date_envoi"),
                        rs.getBoolean("lu")
                );
                messages.add(message);
            }
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }

        return messages;
    }

    public List<MessagePrive> getMessagesBySender(String senderEmail) {
        List<MessagePrive> messages = new ArrayList<>();
        String requete = "SELECT * FROM messagerie_privee WHERE sender_email = ? ORDER BY date_envoi DESC";

        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setString(1, senderEmail);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                MessagePrive message = new MessagePrive(
                        rs.getInt("id_message"),
                        rs.getString("sender_email"),
                        rs.getString("receiver_email"),
                        rs.getString("contenu"),
                        rs.getTimestamp("date_envoi"),
                        rs.getBoolean("lu")
                );
                messages.add(message);
            }
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }

        return messages;
    }

    public List<MessagePrive> getConversation(String email1, String email2) {
        List<MessagePrive> messages = new ArrayList<>();
        String requete = "SELECT * FROM messagerie_privee WHERE " +
                "((sender_email = ? AND receiver_email = ?) OR " +
                "(sender_email = ? AND receiver_email = ?)) " +
                "ORDER BY date_envoi ASC";

        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setString(1, email1);
            ps.setString(2, email2);
            ps.setString(3, email2);
            ps.setString(4, email1);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                MessagePrive message = new MessagePrive(
                        rs.getInt("id_message"),
                        rs.getString("sender_email"),
                        rs.getString("receiver_email"),
                        rs.getString("contenu"),
                        rs.getTimestamp("date_envoi"),
                        rs.getBoolean("lu")
                );
                messages.add(message);
            }
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }

        return messages;
    }

    public void markAsRead(int messageId) {
        String requete = "UPDATE messagerie_privee SET lu = true WHERE id_message = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setInt(1, messageId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }
    }

    public int getUnreadCount(String receiverEmail) {
        String requete = "SELECT COUNT(*) FROM messagerie_privee WHERE receiver_email = ? AND lu = false";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setString(1, receiverEmail);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }
        return 0;
    }

    @Override
    public void ajouterForumPost(MessagePrive messagePrive) {

    }

    @Override
    public void modifierForumPost(MessagePrive messagePrive) {

    }

    @Override
    public void supprimerForumPost(int id) {

    }

    @Override
    public List<MessagePrive> afficherForumPosts() {
        return List.of();
    }

    @Override
    public MessagePrive getById(int id) {
        String requete = "SELECT * FROM messagerie_privee WHERE id_message = ?";
        try {
            PreparedStatement ps = cnx.prepareStatement(requete);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                MessagePrive message = new MessagePrive(
                        rs.getInt("id_message"),
                        rs.getString("sender_email"),
                        rs.getString("receiver_email"),
                        rs.getString("contenu"),
                        rs.getTimestamp("date_envoi"),
                        rs.getBoolean("lu")
                );
                return message;
            }
        } catch (SQLException ex) {
            System.err.println("Erreur: " + ex.getMessage());
        }
        return null;
    }
}