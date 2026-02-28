package entities;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {
    private static ConfigManager instance;
    private Properties properties;

    private ConfigManager() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                System.out.println("⚠️ Fichier config.properties non trouvé");
                return;
            }
            properties.load(input);
            System.out.println("✅ Configuration chargée avec succès");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    // AJOUTER CETTE MÉTHODE pour getProperty()
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getTwilioAccountSid() {
        return properties.getProperty("twilio.account.sid");
    }

    public String getTwilioAuthToken() {
        return properties.getProperty("twilio.auth.token");
    }

    public String getTwilioPhoneNumber() {
        return properties.getProperty("twilio.phone.number");
    }

    public String getApiKey() {
        return properties.getProperty("api.key");
    }

    // Méthode pour vérifier si une propriété existe
    public boolean hasProperty(String key) {
        return properties.containsKey(key);
    }

    // Méthode pour recharger la configuration
    public void reload() {
        instance = null;
        getInstance();
    }
}