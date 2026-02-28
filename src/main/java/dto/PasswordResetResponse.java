// dto/PasswordResetResponse.java
package dto;

public class PasswordResetResponse {
    private boolean success;
    private String message;
    private String resetToken;
    private String phoneNumber;

    public PasswordResetResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public PasswordResetResponse(boolean success, String message, String resetToken, String phoneNumber) {
        this.success = success;
        this.message = message;
        this.resetToken = resetToken;
        this.phoneNumber = phoneNumber;
    }

    // Méthodes statiques pour créer des réponses
    public static PasswordResetResponse success(String message, String resetToken, String phoneNumber) {
        return new PasswordResetResponse(true, message, resetToken, phoneNumber);
    }

    public static PasswordResetResponse failure(String message) {
        return new PasswordResetResponse(false, message);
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

    public String getResetToken() {
        return resetToken;
    }

    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}