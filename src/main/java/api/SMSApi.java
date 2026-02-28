package api;

import com.google.gson.Gson;
import entities.ConfigManager;
import services.SMSService;
import spark.Spark;

import java.util.HashMap;
import java.util.Map;

import static spark.Spark.*;

class SMSAPI {
    private final SMSService smsService;
    private final ConfigManager config;
    private final Gson gson;

    public SMSAPI() {
        this.smsService = new SMSService();
        this.config = ConfigManager.getInstance();
        this.gson = new Gson();
    }

    public void startServer() {
        // Configuration du port
        port(8080);

        // Middleware pour vérifier la clé API
        before("/api/*", (request, response) -> {
            String apiKey = request.headers("X-API-Key");
            if (apiKey == null || !apiKey.equals(config.getApiKey())) {
                halt(401, "Clé API invalide ou manquante");
            }
        });

        // Endpoint pour envoyer un SMS
        post("/api/send-sms", (request, response) -> {
            // Parse du body JSON
            SMSRequest smsRequest = gson.fromJson(request.body(), SMSRequest.class);

            // Validation
            if (smsRequest.getPhoneNumber() == null || smsRequest.getMessage() == null) {
                response.status(400);
                return gson.toJson(Map.of("error", "Numéro de téléphone et message requis"));
            }

            // Envoi du SMS
            smsService.sendCustomSMS(smsRequest.getPhoneNumber(), smsRequest.getMessage());

            // Réponse
            response.status(200);
            response.type("application/json");
            return gson.toJson(Map.of(
                    "status", "success",
                    "message", "SMS envoyé avec succès"
            ));
        });

        // Endpoint pour vérifier que l'API fonctionne
        get("/api/health", (request, response) -> {
            response.type("application/json");
            return gson.toJson(Map.of("status", "API opérationnelle"));
        });

        System.out.println("API démarrée sur http://localhost:8080");
    }

    // Classe interne pour les requêtes SMS
    private static class SMSRequest {
        private String phoneNumber;
        private String message;

        public String getPhoneNumber() { return phoneNumber; }
        public String getMessage() { return message; }
    }
}