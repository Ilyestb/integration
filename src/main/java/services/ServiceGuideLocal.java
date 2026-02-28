package services;

import entities.GuideLocal;
import utils.MyDatabase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceGuideLocal implements IService<GuideLocal> {

    private Connection connection;

    public ServiceGuideLocal() {
        connection = MyDatabase.getInstance().getConnection();
    }

    @Override
    public void ajouter(GuideLocal guideLocal) throws SQLException {

        String req = "INSERT INTO guide_local(nom, langue, experience, contact, disponibilite) " +
                "VALUES ('" + guideLocal.getNom() + "','" +
                guideLocal.getLangue() + "'," +
                guideLocal.getExperience() + ",'" +
                guideLocal.getContact() + "'," +
                guideLocal.isDisponibilite() + ")";

        Statement st = connection.createStatement();
        st.executeUpdate(req);
    }

    @Override
    public void modifier(GuideLocal guideLocal) throws SQLException {

        String req = "UPDATE guide_local SET nom=?, langue=?, experience=?, contact=?, disponibilite=? WHERE id_guide=?";
        PreparedStatement ps = connection.prepareStatement(req);

        ps.setString(1, guideLocal.getNom());
        ps.setString(2, guideLocal.getLangue());
        ps.setInt(3, guideLocal.getExperience());
        ps.setString(4, guideLocal.getContact());
        ps.setBoolean(5, guideLocal.isDisponibilite());
        ps.setInt(6, guideLocal.getIdGuide());

        ps.executeUpdate();
        System.out.println("Guide modifié");
    }

    @Override
    public void supprimer(GuideLocal guideLocal) throws SQLException {

        String req = "DELETE FROM guide_local WHERE id_guide=?";
        PreparedStatement ps = connection.prepareStatement(req);
        ps.setInt(1, guideLocal.getIdGuide());
        ps.executeUpdate();

        System.out.println("Guide supprimé");
    }

    @Override
    public List<GuideLocal> recuperer() throws SQLException {

        List<GuideLocal> guides = new ArrayList<>();
        String req = "SELECT * FROM guide_local";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(req);

        while (rs.next()) {
            int id = rs.getInt("id_guide");
            String nom = rs.getString("nom");
            String langue = rs.getString("langue");
            int experience = rs.getInt("experience");
            String contact = rs.getString("contact");
            boolean disponibilite = rs.getBoolean("disponibilite");

            GuideLocal guide = new GuideLocal(id, nom, langue, experience, contact, disponibilite);
            guides.add(guide);
        }

        return guides;
    }
    public boolean exists(int idGuide) throws SQLException {
        String sql = "SELECT COUNT(*) FROM guide_local WHERE id_guide = ?";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, idGuide);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) > 0;
        }
        return false;
    }

}
