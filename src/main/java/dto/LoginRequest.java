package dto;  // Adaptez selon votre package

import com.google.gson.annotations.SerializedName;

public class LoginRequest {

    @SerializedName("username")
    private String username;

    @SerializedName("password")
    private String password;

    @SerializedName("apiKey")
    private String apiKey;

    @SerializedName("email")
    private String email;

    // Constructeurs
    public LoginRequest() {
        // Constructeur par défaut nécessaire pour la désérialisation JSON
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public LoginRequest(String username, String password, String apiKey) {
        this.username = username;
        this.password = password;
        this.apiKey = apiKey;
    }

    // Getters et Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Méthode de validation
    public boolean isValid() {
        return username != null && !username.trim().isEmpty()
                && password != null && !password.trim().isEmpty();
    }

    // Méthode pour vérifier si c'est une connexion avec API Key
    public boolean isApiKeyLogin() {
        return apiKey != null && !apiKey.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "LoginRequest{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", apiKeyPresent=" + (apiKey != null && !apiKey.isEmpty()) +
                '}';
    }
}