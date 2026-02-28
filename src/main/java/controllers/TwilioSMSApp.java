package controllers;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class TwilioSMSApp extends Application {

    // Configuration intégrée directement dans l'application
    private static final String TWILIO_ACCOUNT_SID = "US0d5e0bf821127294460319320d8b5028";  // Remplacez
    private static final String TWILIO_AUTH_TOKEN = "bb3d1a8798823220a2afc65dd3349547";    // Remplacez
    private static final String TWILIO_PHONE_NUMBER = "+21690495297";                       // Remplacez
    private static final String API_KEY = "6dt}ZhZcX5}BRO]@";                       // Votre clé API

    private TextField phoneField;
    private TextArea messageArea;
    private PasswordField apiKeyField;
    private Label statusLabel;
    private TextArea logArea;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("📱 Application SMS avec Twilio");

        // Layout principal
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f4f4f4;");

        // Titre
        Label titleLabel = new Label("Envoi de SMS avec Twilio");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Section authentification
        TitledPane authPane = createAuthPane();

        // Section envoi SMS
        TitledPane smsPane = createSMSPane();

        // Bouton d'envoi
        Button sendButton = new Button("📤 Envoyer le SMS");
        sendButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10px 20px;");
        sendButton.setOnAction(e -> sendSMS());

        // Zone de logs
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(8);
        logArea.setStyle("-fx-font-family: monospace;");

        // Status
        statusLabel = new Label("Prêt à envoyer des SMS");
        statusLabel.setStyle("-fx-text-fill: #7f8c8d;");

        root.getChildren().addAll(
                titleLabel,
                authPane,
                smsPane,
                sendButton,
                new Label("📋 Journal d'activité:"),
                logArea,
                statusLabel
        );

        Scene scene = new Scene(root, 600, 650);
        primaryStage.setScene(scene);
        primaryStage.show();

        log("✅ Application démarrée");
        log("🔑 Clé API à utiliser: " + API_KEY);
        log("📞 Numéro Twilio: " + TWILIO_PHONE_NUMBER);
    }

    private TitledPane createAuthPane() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        grid.add(new Label("Clé API:"), 0, 0);
        apiKeyField = new PasswordField();
        apiKeyField.setPromptText("Entrez votre clé API");
        grid.add(apiKeyField, 1, 0);

        Label apiKeyHint = new Label("(Utilisez: " + API_KEY + ")");
        apiKeyHint.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11px;");
        grid.add(apiKeyHint, 1, 1);

        TitledPane pane = new TitledPane("🔐 Authentification", grid);
        pane.setCollapsible(false);
        return pane;
    }

    private TitledPane createSMSPane() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        grid.add(new Label("📞 Numéro:"), 0, 0);
        phoneField = new TextField();
        phoneField.setPromptText("+21690495297");
        phoneField.setPrefWidth(300);
        grid.add(phoneField, 1, 0);

        grid.add(new Label("💬 Message:"), 0, 1);
        messageArea = new TextArea();
        messageArea.setPromptText("Votre message...");
        messageArea.setPrefRowCount(4);
        messageArea.setPrefWidth(300);
        grid.add(messageArea, 1, 1);

        Label phoneHint = new Label("Format: +21690495297");
        phoneHint.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11px;");
        grid.add(phoneHint, 1, 2);

        TitledPane pane = new TitledPane("📨 Composition du SMS", grid);
        pane.setCollapsible(false);
        return pane;
    }

    private void sendSMS() {
        String phone = phoneField.getText().trim();
        String message = messageArea.getText().trim();
        String apiKey = apiKeyField.getText();

        // Validation
        if (phone.isEmpty() || message.isEmpty() || apiKey.isEmpty()) {
            showAlert("Erreur", "Veuillez remplir tous les champs");
            return;
        }

        // Vérification de la clé API
        if (!API_KEY.equals(apiKey)) {
            log("❌ Échec: Clé API invalide");
            showAlert("Erreur", "Clé API invalide!");
            return;
        }

        // Désactiver le bouton pendant l'envoi
        statusLabel.setText("📤 Envoi en cours...");

        // Envoyer dans un thread séparé
        new Thread(() -> {
            try {
                // Initialisation Twilio
                Twilio.init(TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN);

                // Envoi du SMS
                Message twilioMessage = Message.creator(
                        new PhoneNumber(phone),
                        new PhoneNumber(TWILIO_PHONE_NUMBER),
                        message
                ).create();

                // Mise à jour de l'interface
                Platform.runLater(() -> {
                    log("✅ SMS envoyé avec succès!");
                    log("📱 Vers: " + phone);
                    log("📝 Message: " + message);
                    log("🆔 SID: " + twilioMessage.getSid());
                    log("📊 Statut: " + twilioMessage.getStatus());
                    log("---");

                    statusLabel.setText("✅ SMS envoyé avec succès!");

                    // Effacer les champs
                    phoneField.clear();
                    messageArea.clear();
                    apiKeyField.clear();
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    log("❌ Erreur: " + e.getMessage());
                    statusLabel.setText("❌ Échec de l'envoi");
                    showAlert("Erreur Twilio", e.getMessage());
                });
            }
        }).start();
    }

    private void log(String message) {
        Platform.runLater(() -> {
            logArea.appendText(message + "\n");
        });
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        // Vérification que les identifiants sont configurés
        if (TWILIO_ACCOUNT_SID.equals("ACxxxxxxxxxxxxxxxxxxxxxxxxxxxxx") ||
                TWILIO_AUTH_TOKEN.equals("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx") ||
                TWILIO_PHONE_NUMBER.equals("+1234567890")) {

            System.err.println("⚠️  ATTENTION: Vous devez configurer vos identifiants Twilio dans le code!");
            System.err.println("Modifiez les constantes dans la classe TwilioSMSApp:");
            System.err.println("- TWILIO_ACCOUNT_SID");
            System.err.println("- TWILIO_AUTH_TOKEN");
            System.err.println("- TWILIO_PHONE_NUMBER");

            // On peut quand même démarrer l'application
        }

        launch(args);
    }
}