package services;

import utils.MyDatabase;
import java.sql.*;
import java.util.UUID;

public class ServicePaiement {

    private final Connection cnx = MyDatabase.getInstance().getConnection();

    public String payerStripe(int reservationId, double montant, String stripeSessionId) throws SQLException {

        String sql = """
        INSERT INTO paiement (id_reservation, montant, methode, statut, transaction_id)
        VALUES (?, ?, ?, ?, ?)
    """;

        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ps.setDouble(2, montant);
            ps.setString(3, "STRIPE");       // méthode
            ps.setString(4, "PAID");         // statut
            ps.setString(5, stripeSessionId); // transaction id Stripe
            ps.executeUpdate();
        }

        return stripeSessionId;
    }
}