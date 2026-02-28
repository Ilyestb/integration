package entities;

import java.sql.Timestamp;

public class MessagePrive {
    private int id_message;
    private String contenu;
    private Timestamp date_envoi;
    private boolean lu;
    private String sender_email;
    private String receiver_email;

    // Constructeur complet
    public MessagePrive(int id_message, String sender_email, String receiver_email,
                        String contenu, Timestamp date_envoi, boolean lu) {
        this.id_message = id_message;
        this.sender_email = sender_email;
        this.receiver_email = receiver_email;
        this.contenu = contenu;
        this.date_envoi = date_envoi;
        this.lu = lu;
    }

    // Constructeur sans ID (pour nouveau message)
    public MessagePrive(String sender_email, String receiver_email, String contenu) {
        this.sender_email = sender_email;
        this.receiver_email = receiver_email;
        this.contenu = contenu;
        this.date_envoi = new Timestamp(System.currentTimeMillis());
        this.lu = false;
    }

    // Constructeur par défaut
    public MessagePrive() {
        this.date_envoi = new Timestamp(System.currentTimeMillis());
        this.lu = false;
    }

    // Getters et Setters
    public int getId_message() {
        return id_message;
    }

    public void setId_message(int id_message) {
        this.id_message = id_message;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Timestamp getDate_envoi() {
        return date_envoi;
    }

    public void setDate_envoi(Timestamp date_envoi) {
        this.date_envoi = date_envoi;
    }

    public boolean isLu() {
        return lu;
    }

    public void setLu(boolean lu) {
        this.lu = lu;
    }

    public String getSender_email() {
        return sender_email;
    }

    public void setSender_email(String sender_email) {
        this.sender_email = sender_email;
    }

    public String getReceiver_email() {
        return receiver_email;
    }

    public void setReceiver_email(String receiver_email) {
        this.receiver_email = receiver_email;
    }

    @Override
    public String toString() {
        return "MessagePrive{" +
                "id_message=" + id_message +
                ", sender_email='" + sender_email + '\'' +
                ", receiver_email='" + receiver_email + '\'' +
                ", contenu='" + contenu + '\'' +
                ", date_envoi=" + date_envoi +
                ", lu=" + lu +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MessagePrive that = (MessagePrive) o;
        return id_message == that.id_message;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id_message);
    }
}