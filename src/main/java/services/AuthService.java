package services;

import dto.ForgotPasswordRequest;
import dto.LoginRequest;
import dto.LoginResponse;
import dto.PasswordResetResponse;
import entities.Utilisateur;

import java.sql.SQLException;
import java.util.UUID;  // IMPORTANT: Ajouter cet import

public class AuthService {

    private ServiceUtilisateur utilisateurService;
    private SMSService smsService;  // Ajouté pour l'envoi de SMS

    public AuthService() {
        this.utilisateurService = new ServiceUtilisateur();
        this.smsService = new SMSService();
    }

    public LoginResponse authenticate(LoginRequest loginRequest) {
        try {
            String email = loginRequest.getEmail();
            String password = loginRequest.getPassword();

            // Validation des entrées
            if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
                return LoginResponse.failure("Email et mot de passe requis");
            }

            // Chercher l'utilisateur par email
            Utilisateur user = utilisateurService.getByEmail(email);

            if (user == null) {
                return LoginResponse.failure("Email ou mot de passe incorrect");
            }

            // Vérifier le mot de passe
            if (!verifyPassword(password, user.getMotDePasse())) {
                return LoginResponse.failure("Email ou mot de passe incorrect");
            }

            // Générer un token
            String token = generateToken(user);

            return LoginResponse.success(
                    "Connexion réussie",
                    token,
                    String.valueOf(user.getId()),
                    user.getRole().toString()
            );

        } catch (Exception e) {
            e.printStackTrace();
            return LoginResponse.failure("Erreur lors de l'authentification: " + e.getMessage());
        }
    }

    /**
     * Traitement de la demande de mot de passe oublié
     */
    public PasswordResetResponse processForgotPassword(ForgotPasswordRequest request) {
        try {
            String email = request.getEmail();           // <-- Maintenant reconnu
            String phone = request.getPhoneNumber();      // <-- Maintenant reconnu
            String username = request.getUsername();

            Utilisateur user = null;

            // Chercher l'utilisateur par différents critères
            if (email != null && !email.isEmpty()) {
                user = utilisateurService.getByEmail(email);
            } else if (phone != null && !phone.isEmpty()) {
                user = utilisateurService.getByPhone(phone);
            } else if (username != null && !username.isEmpty()) {
                // Si vous avez une méthode pour chercher par username
                // user = utilisateurService.getByUsername(username);
            }

            if (user == null) {
                return PasswordResetResponse.failure("Aucun utilisateur trouvé avec ces informations");
            }

            // Vérifier que le service SMS est configuré
            if (!smsService.isConfigured()) {
                return PasswordResetResponse.failure("Service SMS non configuré");
            }

            // Générer un token unique (6 caractères)
            String resetToken = UUID.randomUUID().toString().substring(0, 6).toUpperCase();

            // Envoyer le SMS avec le token
            boolean smsSent = smsService.sendPasswordResetSMS(user.getTelephone(), resetToken);

            if (smsSent) {
                return PasswordResetResponse.success(
                        "Code de réinitialisation envoyé par SMS",
                        resetToken,
                        user.getTelephone()
                );
            } else {
                return PasswordResetResponse.failure("Échec de l'envoi du SMS");
            }

        } catch (Exception e) {
            e.printStackTrace();
            return PasswordResetResponse.failure("Erreur lors du traitement: " + e.getMessage());
        }
    }

    /**
     * Valide un token JWT ou d'authentification
     */
    public boolean validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }

        // Implémentation simple - à améliorer selon votre système d'authentification
        // Par exemple, vérifier si le token commence par "token_" et contient un ID valide
        if (token.startsWith("token_")) {
            try {
                String[] parts = token.split("_");
                if (parts.length >= 2) {
                    String userId = parts[1];
                    // Vérifier si l'utilisateur existe toujours
                    Utilisateur user = utilisateurService.getById(Integer.parseInt(userId));
                    return user != null;
                }
            } catch (NumberFormatException e) {
                return false;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        return false;
    }

    private boolean verifyPassword(String inputPassword, String storedPassword) {
        // À améliorer avec BCrypt plus tard
        return inputPassword != null && inputPassword.equals(storedPassword);
    }

    private String generateToken(Utilisateur user) {
        return "token_" + user.getId() + "_" + System.currentTimeMillis();
    }
}