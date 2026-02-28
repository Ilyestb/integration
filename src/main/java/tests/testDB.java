// TestDB.java
package tests;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

class TestDB {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/travelease?useSSL=false&serverTimezone=UTC";
        String user = "root";
        String password = "";  // Votre mot de passe

        System.out.println("🔍 Test de connexion à MySQL...");
        System.out.println("URL: " + url);
        System.out.println("User: " + user);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Connexion réussie !");
            conn.close();
        } catch (ClassNotFoundException e) {
            System.out.println("❌ Driver MySQL non trouvé !");
        } catch (SQLException e) {
            System.out.println("❌ Erreur SQL: " + e.getMessage());
            System.out.println("État SQL: " + e.getSQLState());
            System.out.println("Code erreur: " + e.getErrorCode());
        }
    }
}