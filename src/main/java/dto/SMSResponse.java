// dto/SMSResponse.java
package dto;

public class SMSResponse {
    private boolean success;
    private String message;
    private String messageId;
    private String errorCode;

    public SMSResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public SMSResponse(boolean success, String message, String messageId) {
        this.success = success;
        this.message = message;
        this.messageId = messageId;
    }

    public static SMSResponse success(String message, String messageId) {
        return new SMSResponse(true, message, messageId);
    }

    public static SMSResponse failure(String error) {
        return new SMSResponse(false, error);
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

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}