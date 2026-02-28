package dto;

public class SMSRequest {
    private String phoneNumber;
    private String message;
    private String resetToken;

    public SMSRequest() {}

    public SMSRequest(String phoneNumber, String message) {
        this.phoneNumber = phoneNumber;
        this.message = message;
    }

    public SMSRequest(String phoneNumber, String resetToken, boolean isResetSMS) {
        this.phoneNumber = phoneNumber;
        this.resetToken = resetToken;
        this.message = "Votre code de réinitialisation est: " + resetToken;
    }

    // Validation du numéro de téléphone
    public boolean isValid() {
        return phoneNumber != null && !phoneNumber.isEmpty()
                && phoneNumber.matches("^[0-9+\\s-]{8,15}$");
    }

    // Getters et Setters
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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
}