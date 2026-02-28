package services;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Service pour récupérer la description d'un lieu depuis Wikipedia
 * API : https://fr.wikipedia.org/api/rest_v1/page/summary/{lieu}
 * ✅ Gratuit, sans clé API, sans limite
 */
public class WikipediaService {

    private static final String BASE_URL = "https://fr.wikipedia.org/api/rest_v1/page/summary/";

    // ── Résultat retourné ────────────────────────────────────────
    public static class WikiResult {
        public boolean found;
        public String  title;
        public String  description;
        public String  extract;       // Résumé court
        public String  extractFull;   // Résumé complet
        public String  pageUrl;       // Lien vers la page Wikipedia
        public String  imageUrl;      // Image Wikipedia du lieu
        public String  message;

        public WikiResult(boolean found, String title, String description,
                          String extract, String extractFull,
                          String pageUrl, String imageUrl, String message) {
            this.found       = found;
            this.title       = title;
            this.description = description;
            this.extract     = extract;
            this.extractFull = extractFull;
            this.pageUrl     = pageUrl;
            this.imageUrl    = imageUrl;
            this.message     = message;
        }
    }

    // ── Rechercher un lieu ───────────────────────────────────────
    public WikiResult search(String lieu) {
        if (lieu == null || lieu.isBlank()) {
            return new WikiResult(false, null, null, null, null, null, null,
                    "Veuillez entrer un lieu.");
        }

        try {
            // Encoder le lieu pour l'URL
            String encoded = URLEncoder.encode(lieu.trim(), StandardCharsets.UTF_8)
                    .replace("+", "_");

            String urlStr = BASE_URL + encoded;
            URL url = new URL(urlStr);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "TravelEase/1.0 (contact@travel.tn)");

            int code = conn.getResponseCode();

            if (code == 404) {
                // Essayer avec recherche en anglais
                return searchEnglish(lieu);
            }

            if (code != 200) {
                return new WikiResult(false, null, null, null, null, null, null,
                        "⚠️ Erreur API Wikipedia : " + code);
            }

            // Lire la réponse JSON
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();

            return parseResponse(sb.toString());

        } catch (java.net.SocketTimeoutException e) {
            return new WikiResult(false, null, null, null, null, null, null,
                    "⚠️ Délai dépassé. Vérifiez votre connexion.");
        } catch (Exception e) {
            return new WikiResult(false, null, null, null, null, null, null,
                    "⚠️ Erreur : " + e.getMessage());
        }
    }

    // ── Recherche en anglais si FR non trouvé ────────────────────
    private WikiResult searchEnglish(String lieu) {
        try {
            String encoded = URLEncoder.encode(lieu.trim(), StandardCharsets.UTF_8)
                    .replace("+", "_");
            String urlStr = "https://en.wikipedia.org/api/rest_v1/page/summary/" + encoded;

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "TravelEase/1.0");

            if (conn.getResponseCode() != 200) {
                return new WikiResult(false, null, null, null, null, null, null,
                        "❌ Lieu introuvable sur Wikipedia : " + lieu);
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();

            return parseResponse(sb.toString());

        } catch (Exception e) {
            return new WikiResult(false, null, null, null, null, null, null,
                    "❌ Lieu introuvable : " + lieu);
        }
    }

    // ── Parser le JSON manuellement ──────────────────────────────
    private WikiResult parseResponse(String json) {
        try {
            String title       = extractValue(json, "\"title\":");
            String description = extractValue(json, "\"description\":");
            String extract     = extractValue(json, "\"extract\":");
            String pageUrl     = extractValue(json, "\"page_url\":");
            String imageUrl    = extractNestedValue(json, "\"original\"", "\"source\":");

            // Si pas d'image original, essayer thumbnail
            if (imageUrl == null || imageUrl.isEmpty()) {
                imageUrl = extractNestedValue(json, "\"thumbnail\"", "\"source\":");
            }

            // Résumé court (200 caractères max)
            String extractShort = extract != null && extract.length() > 200
                    ? extract.substring(0, 200) + "..."
                    : extract;

            // Lien Wikipedia
            if (pageUrl == null || pageUrl.isEmpty()) {
                pageUrl = extractValue(json, "\"content_urls\"");
                // Extraire depuis desktop.page
                int desktopIdx = json.indexOf("\"desktop\"");
                if (desktopIdx != -1) {
                    String sub = json.substring(desktopIdx);
                    pageUrl = extractValue(sub, "\"page\":");
                }
            }

            if (title == null || title.isEmpty()) {
                return new WikiResult(false, null, null, null, null, null, null,
                        "❌ Aucune information trouvée.");
            }

            return new WikiResult(true, title, description,
                    extractShort, extract, pageUrl, imageUrl,
                    "✅ Information trouvée : " + title);

        } catch (Exception e) {
            return new WikiResult(false, null, null, null, null, null, null,
                    "⚠️ Erreur parsing : " + e.getMessage());
        }
    }

    // ── Extraire valeur simple ───────────────────────────────────
    private String extractValue(String json, String key) {
        int keyIdx = json.indexOf(key);
        if (keyIdx == -1) return null;
        int afterKey = keyIdx + key.length();

        // Passer les espaces
        while (afterKey < json.length() && json.charAt(afterKey) == ' ') afterKey++;

        if (afterKey >= json.length()) return null;
        char first = json.charAt(afterKey);

        if (first == '"') {
            // Valeur string
            int start = afterKey + 1;
            int end = start;
            while (end < json.length()) {
                if (json.charAt(end) == '"' && json.charAt(end - 1) != '\\') break;
                end++;
            }
            return json.substring(start, end)
                    .replace("\\n", "\n")
                    .replace("\\\"", "\"")
                    .replace("\\/", "/");
        }
        return null;
    }

    // ── Extraire valeur imbriquée ────────────────────────────────
    private String extractNestedValue(String json, String parent, String key) {
        int parentIdx = json.indexOf(parent);
        if (parentIdx == -1) return null;
        String sub = json.substring(parentIdx);
        return extractValue(sub, key);
    }
}