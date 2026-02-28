package services;

import entities.Excursion;
import utils.MyDatabase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceExcursion implements IService<Excursion> {

    private Connection connection;

    public ServiceExcursion() {
        connection = MyDatabase.getInstance().getConnection();
    }

    @Override
    public void ajouter(Excursion excursion) throws SQLException {
        String req = "INSERT INTO excursion(nom, lieu, duree, prix, description, id_guide, date_debut, image) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setString(1, excursion.getNom());
        ps.setString(2, excursion.getLieu());
        ps.setInt(3, excursion.getDuree());
        ps.setDouble(4, excursion.getPrix());
        ps.setString(5, excursion.getDescription());
        ps.setInt(6, excursion.getIdGuide());
        ps.setString(7, excursion.getDateDebut());
        ps.setString(8, excursion.getImage());

        ps.executeUpdate();
        System.out.println("Excursion ajoutée");
    }

    @Override
    public void modifier(Excursion excursion) throws SQLException {
        String req = "UPDATE excursion SET nom=?, lieu=?, duree=?, prix=?, description=?, id_guide=?, date_debut=?, image=? " +
                "WHERE id_excursion=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setString(1, excursion.getNom());
        ps.setString(2, excursion.getLieu());
        ps.setInt(3, excursion.getDuree());
        ps.setDouble(4, excursion.getPrix());
        ps.setString(5, excursion.getDescription());
        ps.setInt(6, excursion.getIdGuide());
        ps.setString(7, excursion.getDateDebut());
        ps.setString(8, excursion.getImage());
        ps.setInt(9, excursion.getIdExcursion());

        ps.executeUpdate();
        System.out.println("Excursion modifiée");
    }

    @Override
    public void supprimer(Excursion excursion) throws SQLException {
        String req = "DELETE FROM excursion WHERE id_excursion=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setInt(1, excursion.getIdExcursion());
        ps.executeUpdate();

        System.out.println("Excursion supprimée");
    }

    @Override
    public List<Excursion> recuperer() throws SQLException {
        List<Excursion> excursions = new ArrayList<>();
        String req = "SELECT * FROM excursion";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(req);

        while (rs.next()) {
            int id = rs.getInt("id_excursion");
            String nom = rs.getString("nom");
            String lieu = rs.getString("lieu");
            int duree = rs.getInt("duree");
            double prix = rs.getDouble("prix");
            String description = rs.getString("description");
            int idGuide = rs.getInt("id_guide");
            String dateDebut = rs.getString("date_debut");
            String image = rs.getString("image");

            Excursion excursion = new Excursion(id, nom, lieu, duree, prix, description, idGuide, dateDebut, image);
            excursions.add(excursion);
        }

        return excursions;
    }
}
