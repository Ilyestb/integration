package dto;

public class LoginResponse {
    private boolean success;
    private String message;
    private String token;
    private String userId;
    private String role;

    public LoginResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public LoginResponse(boolean success, String message, String token, String userId, String role) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.userId = userId;
        this.role = role;
    }

    // Méthode statique pour créer une réponse de succès
    public static LoginResponse success(String message, String token, String userId, String role) {
        return new LoginResponse(true, message, token, userId, role);
    }

    // Méthode statique pour créer une réponse d'échec
    public static LoginResponse failure(String message) {
        return new LoginResponse(false, message);
    }

    // Getters et Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}