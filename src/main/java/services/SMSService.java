package services;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import entities.ConfigManager;
import dto.SMSResponse;  // Utilisation du DTO

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

public class SMSService {
    private static final String ACCOUNT_SID;
    private static final String AUTH_TOKEN;
    private static final String FROM_PHONE;

    static {
        // Charger la configuration
        ConfigManager config = ConfigManager.getInstance();

        ACCOUNT_SID = config.getTwilioAccountSid();
        AUTH_TOKEN = config.getTwilioAuthToken();
        FROM_PHONE = config.getTwilioPhoneNumber();

        System.out.println("📋 Configuration chargée:");
        System.out.println("  - Account SID: " + maskString(ACCOUNT_SID));
        System.out.println("  - From Phone: " + FROM_PHONE);

        // Initialiser Twilio si les identifiants sont présents
        if (ACCOUNT_SID != null && AUTH_TOKEN != null &&
                !ACCOUNT_SID.isEmpty() && !AUTH_TOKEN.isEmpty()) {

            Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
            System.out.println("✅ Twilio initialisé avec succès");
        } else {
            System.out.println("❌ Identifiants Twilio manquants");
        }
    }

    /**
     * Envoyer un SMS de réinitialisation de mot de passe
     */
    public boolean sendPasswordResetSMS(String toPhoneNumber, String resetToken) {
        System.out.println("📱 Tentative d'envoi SMS à: " + toPhoneNumber);

        if (!isConfigured()) {
            System.err.println("❌ Service SMS non configuré correctement");
            return false;
        }

        try {
            String formattedPhone = formatPhoneNumber(toPhoneNumber);
            System.out.println("📞 Numéro formaté: " + formattedPhone);

            String messageBody = String.format(
                    "🔐 TRAVEL EASE - Récupération de mot de passe\n\n" +
                            "Votre code de réinitialisation est: %s\n\n" +
                            "Ce code expirera dans 15 minutes.\n" +
                            "Si vous n'avez pas demandé cette réinitialisation, ignorez ce message.",
                    resetToken
            );

            Message message = Message.creator(
                    new PhoneNumber(formattedPhone),
                    new PhoneNumber(FROM_PHONE),
                    messageBody
            ).create();

            System.out.println("✅ SMS envoyé avec succès! SID: " + message.getSid());
            return true;

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'envoi du SMS: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Envoyer un SMS personnalisé
     */
    public boolean sendCustomSMS(String toPhoneNumber, String message) {
        System.out.println("📱 Tentative d'envoi SMS personnalisé à: " + toPhoneNumber);

        if (!isConfigured()) {
            System.err.println("❌ Service SMS non configuré");
            return false;
        }

        try {
            String formattedPhone = formatPhoneNumber(toPhoneNumber);

            Message sms = Message.creator(
                    new PhoneNumber(formattedPhone),
                    new PhoneNumber(FROM_PHONE),
                    message
            ).create();

            System.out.println("✅ SMS personnalisé envoyé - SID: " + sms.getSid());
            return true;

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'envoi du SMS personnalisé: " + e.getMessage());
            return false;
        }
    }

    /**
     * Formater le numéro de téléphone
     */
    private String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return phoneNumber;
        }

        String cleaned = phoneNumber.replaceAll("[^0-9+]", "");

        if (!cleaned.startsWith("+")) {
            if (cleaned.length() == 8) {
                cleaned = "+216" + cleaned;
            } else if (cleaned.length() == 10 && cleaned.startsWith("0")) {
                cleaned = "+216" + cleaned.substring(1);
            } else {
                cleaned = "+216" + cleaned;
            }
        }

        return cleaned;
    }

    /**
     * Vérifier si le service SMS est configuré correctement
     */
    public boolean isConfigured() {
        boolean hasSid = ACCOUNT_SID != null && !ACCOUNT_SID.isEmpty();
        boolean hasToken = AUTH_TOKEN != null && !AUTH_TOKEN.isEmpty();
        boolean hasPhone = FROM_PHONE != null && !FROM_PHONE.isEmpty();

        boolean configured = hasSid && hasToken && hasPhone;

        System.out.println("🔍 Vérification configuration SMS:");
        System.out.println("  - Account SID présent: " + hasSid);
        System.out.println("  - Auth Token présent: " + hasToken);
        System.out.println("  - Phone Number présent: " + hasPhone);
        System.out.println("  - Configuration complète: " + configured);

        return configured;
    }

    /**
     * Obtenir des informations sur le statut d'un SMS - RETOURNE dto.SMSResponse
     */
    public SMSResponse getSMSStatus(String sid) {
        try {
            if (!isConfigured()) {
                return SMSResponse.failure("Service SMS non configuré");
            }

            Message message = Message.fetcher(sid).fetch();
            return SMSResponse.success("Statut récupéré: " + message.getStatus(), sid);
        } catch (Exception e) {
            return SMSResponse.failure("Erreur: " + e.getMessage());
        }
    }

    /**
     * Obtenir l'historique des SMS (simulé)
     */
    public Map<String, Object> getSMSHistory(int page, int limit) {
        Map<String, Object> history = new HashMap<>();
        history.put("page", page);
        history.put("limit", limit);
        history.put("total", 0);
        history.put("messages", new ArrayList<>());
        return history;
    }

    /**
     * Obtenir les crédits du compte (simulé)
     */
    public String getAccountCredits() {
        return "Non disponible";
    }

    /**
     * Masquer une chaîne pour l'affichage
     */
    private static String maskString(String str) {
        if (str == null || str.length() < 8) return "****";
        return str.substring(0, 4) + "****" + str.substring(str.length() - 4);
    }
}