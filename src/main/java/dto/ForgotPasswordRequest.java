// dto/ForgotPasswordRequest.java
package dto;

public class ForgotPasswordRequest {

    private String email;
    private String username;
    private String phoneNumber;

    // Constructeurs
    public ForgotPasswordRequest() {}

    public ForgotPasswordRequest(String email) {
        this.email = email;
    }

    // Getters et Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    // Méthode de validation
    public boolean isValid() {
        return (email != null && !email.trim().isEmpty())
                || (username != null && !username.trim().isEmpty())
                || (phoneNumber != null && !phoneNumber.trim().isEmpty());
    }

    @Override
    public String toString() {
        return "ForgotPasswordRequest{" +
                "email='" + email + '\'' +
                ", username='" + username + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}