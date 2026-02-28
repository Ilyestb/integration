package api;

import dto.LoginRequest;
import dto.LoginResponse;
import dto.ForgotPasswordRequest;
import dto.PasswordResetResponse;
import dto.SMSRequest;
import dto.SMSResponse;
import services.SMSService;
import services.AuthService;
import entities.ConfigManager;  // Utiliser ConfigManager au lieu de TwilioSMSApp

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import spark.Spark;
import spark.Request;
import spark.Response;

import java.util.HashMap;
import java.util.Map;

import static spark.Spark.*;

public class ApiRest {

    private final Gson gson;
    private final SMSService smsService;
    private final AuthService authService;
    private final String apiKey;

    // Constructeur
    public ApiRest() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
        this.smsService = new SMSService();
        this.authService = new AuthService();

        // CORRIGÉ: Utiliser ConfigManager au lieu de TwilioSMSApp
        ConfigManager config = ConfigManager.getInstance();
        this.apiKey = config.getApiKey(); // Récupère la clé API depuis la config
    }

    /**
     * Démarre le serveur API REST
     */
    public void startServer() {
        // Configuration du port
        port(8081);

        // Configuration CORS (Cross-Origin Resource Sharing)
        enableCORS();

        // Middleware pour logger les requêtes
        before((request, response) -> {
            System.out.println("📡 Requête reçue: " + request.requestMethod() + " " + request.pathInfo());
            response.type("application/json");
        });

        // Middleware pour l'authentification (sauf pour les endpoints publics)
        before("/api/protected/*", (request, response) -> {
            if (!isAuthenticated(request)) {
                halt(401, gson.toJson(Map.of(
                        "error", "Non authentifié",
                        "message", "Clé API invalide ou manquante"
                )));
            }
        });

        // ========== ENDPOINTS PUBLICS ==========

        // Health check
        get("/api/health", (request, response) -> {
            return gson.toJson(Map.of(
                    "status", "OK",
                    "message", "API REST opérationnelle",
                    "timestamp", System.currentTimeMillis(),
                    "version", "1.0.0"
            ));
        });

        // Login
        post("/api/login", (request, response) -> {
            try {
                LoginRequest loginRequest = gson.fromJson(request.body(), LoginRequest.class);

                if (loginRequest == null || !loginRequest.isValid()) {
                    response.status(400);
                    return gson.toJson(LoginResponse.failure("Données de connexion invalides"));
                }

                // Authentification
                LoginResponse loginResponse = authService.authenticate(loginRequest);

                if (loginResponse.isSuccess()) {
                    response.status(200);
                } else {
                    response.status(401);
                }

                return gson.toJson(loginResponse);

            } catch (Exception e) {
                response.status(500);
                return gson.toJson(LoginResponse.failure("Erreur serveur: " + e.getMessage()));
            }
        });

        // Mot de passe oublié
        post("/api/forgot-password", (request, response) -> {
            try {
                ForgotPasswordRequest forgotRequest = gson.fromJson(request.body(), ForgotPasswordRequest.class);

                if (forgotRequest == null || !forgotRequest.isValid()) {
                    response.status(400);
                    // CORRIGÉ: "failure" (pas "failuer")
                    return gson.toJson(PasswordResetResponse.failure("Email ou téléphone requis"));
                }

                // Traitement de la demande
                PasswordResetResponse resetResponse = authService.processForgotPassword(forgotRequest);

                if (resetResponse != null && resetResponse.isSuccess()) {
                    response.status(200);
                } else {
                    response.status(404);
                }

                return gson.toJson(resetResponse);

            } catch (Exception e) {
                response.status(500);
                // CORRIGÉ: "failure" (pas "failuer")
                return gson.toJson(PasswordResetResponse.failure("Erreur serveur: " + e.getMessage()));
            }
        });

        // ========== ENDPOINTS PROTÉGÉS ==========

        // Envoyer un SMS
        post("/api/protected/send-sms", (request, response) -> {
            try {
                SMSRequest smsRequest = gson.fromJson(request.body(), SMSRequest.class);

                if (smsRequest == null || !smsRequest.isValid()) {
                    response.status(400);
                    return gson.toJson(SMSResponse.failure("Numéro de téléphone et message requis"));
                }

                // CORRIGÉ: Utiliser la bonne méthode sendSMS
                boolean sent = smsService.sendCustomSMS(smsRequest.getPhoneNumber(), smsRequest.getMessage());

                SMSResponse smsResponse;
                if (sent) {
                    smsResponse = SMSResponse.success("SMS envoyé avec succès", null);
                    response.status(200);
                } else {
                    smsResponse = SMSResponse.failure("Échec de l'envoi du SMS");
                    response.status(500);
                }

                return gson.toJson(smsResponse);

            } catch (Exception e) {
                response.status(500);
                return gson.toJson(SMSResponse.failure("Erreur lors de l'envoi: " + e.getMessage()));
            }
        });

        // Obtenir le statut d'un SMS
        get("/api/protected/sms-status/:sid", (request, response) -> {
            String sid = request.params(":sid");

            SMSResponse statusResponse = smsService.getSMSStatus(sid);

            if (statusResponse.isSuccess()) {
                return gson.toJson(statusResponse);
            } else {
                response.status(404);
                return gson.toJson(statusResponse);
            }
        });

        // Obtenir la liste des SMS envoyés
        get("/api/protected/sms-history", (request, response) -> {
            // Récupérer les paramètres de pagination
            int page = Integer.parseInt(request.queryParamOrDefault("page", "1"));
            int limit = Integer.parseInt(request.queryParamOrDefault("limit", "10"));

            Map<String, Object> history = smsService.getSMSHistory(page, limit);

            return gson.toJson(history);
        });

        // Obtenir les informations du compte
        get("/api/protected/account-info", (request, response) -> {
            ConfigManager config = ConfigManager.getInstance();

            Map<String, Object> accountInfo = new HashMap<>();
            accountInfo.put("accountSid", maskString(config.getTwilioAccountSid()));  // CORRIGÉ
            accountInfo.put("phoneNumber", config.getTwilioPhoneNumber());            // CORRIGÉ
            accountInfo.put("apiKey", maskString(apiKey));
            accountInfo.put("credits", smsService.getAccountCredits());

            return gson.toJson(accountInfo);
        });

        // ========== ENDPOINTS ADMIN ==========

        // Recharger la configuration
        post("/api/admin/reload-config", (request, response) -> {
            if (!isAdmin(request)) {
                response.status(403);
                return gson.toJson(Map.of("error", "Accès non autorisé"));
            }

            // Recharger la configuration
            ConfigManager.getInstance().reload();  // CORRIGÉ

            return gson.toJson(Map.of(
                    "success", true,
                    "message", "Configuration rechargée avec succès"
            ));
        });

        // Après le démarrage
        after((request, response) -> {
            System.out.println("✅ Réponse envoyée: " + response.status());
        });

        // Gestion des erreurs 404
        notFound((request, response) -> {
            response.type("application/json");
            return gson.toJson(Map.of(
                    "error", "Endpoint non trouvé",
                    "path", request.pathInfo(),
                    "method", request.requestMethod()
            ));
        });

        // Gestion des erreurs 500
        internalServerError((request, response) -> {
            response.type("application/json");
            return gson.toJson(Map.of(
                    "error", "Erreur interne du serveur",
                    "message", "Une erreur inattendue s'est produite"
            ));
        });

        System.out.println("🚀 API REST démarrée sur http://localhost:8080");
        System.out.println("📝 Documentation disponible: http://localhost:8080/api/health");
        System.out.println("🔑 Clé API à utiliser: " + maskString(apiKey));
    }

    /**
     * Vérifie si l'utilisateur est authentifié
     */
    private boolean isAuthenticated(Request request) {
        String apiKeyHeader = request.headers("X-API-Key");
        String authHeader = request.headers("Authorization");

        // Vérifier la clé API dans le header
        if (apiKeyHeader != null && apiKeyHeader.equals(this.apiKey)) {
            return true;
        }

        // Vérifier le token Bearer
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return authService.validateToken(token);
        }

        return false;
    }

    /**
     * Vérifie si l'utilisateur est admin
     */
    private boolean isAdmin(Request request) {
        // Logique pour vérifier si l'utilisateur est admin
        String apiKeyHeader = request.headers("X-API-Key");
        return apiKeyHeader != null && apiKeyHeader.equals(this.apiKey) &&
                apiKeyHeader.startsWith("admin_");
    }

    /**
     * Active CORS pour permettre les requêtes depuis d'autres domaines
     */
    private void enableCORS() {
        options("/*", (request, response) -> {
            String accessControlRequestHeaders = request.headers("Access-Control-Request-Headers");
            if (accessControlRequestHeaders != null) {
                response.header("Access-Control-Allow-Headers", accessControlRequestHeaders);
            }

            String accessControlRequestMethod = request.headers("Access-Control-Request-Method");
            if (accessControlRequestMethod != null) {
                response.header("Access-Control-Allow-Methods", accessControlRequestMethod);
            }

            return "OK";
        });

        before((request, response) -> {
            response.header("Access-Control-Allow-Origin", "*");
            response.header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            response.header("Access-Control-Allow-Headers", "Content-Type, Authorization, X-API-Key");
        });
    }

    /**
     * Masque une chaîne pour l'affichage (sécurité)
     */
    private String maskString(String str) {
        if (str == null || str.length() < 8) {
            return "****";
        }
        return str.substring(0, 4) + "****" + str.substring(str.length() - 4);
    }

    /**
     * Arrête le serveur
     */
    public void stopServer() {
        Spark.stop();
        System.out.println("🛑 API REST arrêtée");
    }
}