package tests;

import services.SMSService;

class SMSServiceTest {

    public static void main(String[] args) {
        System.out.println("=== Test du Service SMS ===");

        SMSService smsService = new SMSService();

        // Vérifier la configuration
        if (smsService.isConfigured()) {
            System.out.println("✅ Service SMS configuré correctement");

            // Test d'envoi de SMS
            String testPhone = "+21690495297"; // Remplacez par votre numéro
            String testToken = "ABC123";

            System.out.println("📱 Envoi d'un SMS de test à " + testPhone + "...");

            boolean result = smsService.sendPasswordResetSMS(testPhone, testToken);

            if (result) {
                System.out.println("✅ SMS envoyé avec succès!");
            } else {
                System.out.println("❌ Échec de l'envoi du SMS");
            }
        } else {
            System.out.println("❌ Service SMS non configuré");
            System.out.println("Vérifiez votre fichier config.properties:");
            System.out.println("- twilio.account.sid");
            System.out.println("- twilio.auth.token");
            System.out.println("- twilio.phone.number");
        }

        // Test d'envoi de SMS personnalisé
        System.out.println("\n=== Test SMS Personnalisé ===");
        String customMessage = "Ceci est un message de test de votre application";
        boolean customResult = smsService.sendCustomSMS("+21690495297", customMessage);
        System.out.println(customResult ? "✅ SMS personnalisé envoyé" : "❌ Échec");
    }
}