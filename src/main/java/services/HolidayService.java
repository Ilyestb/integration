package services;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service pour vérifier les jours fériés en Tunisie
 * via l'API Abstract Holidays (https://app.abstractapi.com/api/holidays)
 *
 * ⚠️  Remplacez API_KEY par votre clé obtenue sur :
 *     https://app.abstractapi.com/api/holidays
 */
public class HolidayService {

    private static final String API_KEY  = "b7de11e0c6ca49d68fd3db9426a2ebb3"; // ← remplacer
    private static final String BASE_URL = "https://holidays.abstractapi.com/v1/";
    private static final String COUNTRY  = "TN"; // Tunisie

    // ── Classe résultat ──────────────────────────────────────────
    public static class HolidayResult {
        public boolean isHoliday;
        public String  holidayName;
        public String  message;

        public HolidayResult(boolean isHoliday, String holidayName, String message) {
            this.isHoliday   = isHoliday;
            this.holidayName = holidayName;
            this.message     = message;
        }
    }

    // ── Vérifier une date SQL ────────────────────────────────────
    public HolidayResult checkHoliday(Date date) {
        if (date == null)
            return new HolidayResult(false, null, "Date invalide.");
        LocalDate ld = date.toLocalDate();
        return checkHoliday(ld.getYear(), ld.getMonthValue(), ld.getDayOfMonth());
    }

    // ── Vérifier une date (année, mois, jour) ───────────────────
    public HolidayResult checkHoliday(int year, int month, int day) {
        try {
            String urlStr = BASE_URL
                    + "?api_key=" + API_KEY
                    + "&country="  + COUNTRY
                    + "&year="     + year
                    + "&month="    + month
                    + "&day="      + day;

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("Accept", "application/json");

            int responseCode = conn.getResponseCode();

            if (responseCode == 401) {
                return new HolidayResult(false, null,
                        "❌ Clé API invalide. Vérifiez sur abstractapi.com");
            }
            if (responseCode == 429) {
                return new HolidayResult(false, null,
                        "⚠️ Limite mensuelle atteinte (500 req/mois).");
            }
            if (responseCode != 200) {
                return new HolidayResult(false, null,
                        "⚠️ Erreur API : code " + responseCode);
            }

            // Lire la réponse
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();

            String json = sb.toString().trim();

            // Tableau vide = pas de jour férié
            if (json.equals("[]") || json.equals("[ ]")) {
                return new HolidayResult(false, null,
                        "✅ Pas de jour férié le " + day + "/" + month + "/" + year);
            }

            return parseResponse(json, day, month, year);

        } catch (java.net.SocketTimeoutException e) {
            return new HolidayResult(false, null,
                    "⚠️ Délai dépassé. Vérifiez votre connexion internet.");
        } catch (Exception e) {
            return new HolidayResult(false, null,
                    "⚠️ Erreur : " + e.getMessage());
        }
    }

    // ── Parser le JSON manuellement (sans librairie externe) ────
    private HolidayResult parseResponse(String json, int day, int month, int year) {
        try {
            // Extraire la valeur du champ "name" (premier champ name du JSON)
            String holidayName = extractFirstValue(json, "\"name\":");

            if (holidayName == null || holidayName.isEmpty()) {
                return new HolidayResult(false, null,
                        "✅ Pas de jour férié le " + day + "/" + month + "/" + year);
            }

            String msg = "⚠️ Jour férié : " + holidayName
                    + " (" + day + "/" + month + "/" + year + ")";

            return new HolidayResult(true, holidayName, msg);

        } catch (Exception e) {
            return new HolidayResult(false, null,
                    "⚠️ Erreur parsing : " + e.getMessage());
        }
    }

    // ── Extraire la première valeur d'une clé JSON ───────────────
    private String extractFirstValue(String json, String key) {
        int keyIdx = json.indexOf(key);
        if (keyIdx == -1) return null;
        int start = json.indexOf("\"", keyIdx + key.length()) + 1;
        int end   = json.indexOf("\"", start);
        if (start <= 0 || end <= start) return null;
        return json.substring(start, end);
    }

    // ── Récupérer tous les jours fériés d'une année ─────────────
    public List<String> getAllHolidaysOfYear(int year) {
        List<String> holidays = new ArrayList<>();
        try {
            String urlStr = BASE_URL
                    + "?api_key=" + API_KEY
                    + "&country="  + COUNTRY
                    + "&year="     + year;

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() != 200) return holidays;

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();

            String json = sb.toString();

            // Extraire tous les noms de jours fériés
            int idx = 0;
            while (true) {
                int nameIdx = json.indexOf("\"name\":", idx);
                if (nameIdx == -1) break;
                int start = json.indexOf("\"", nameIdx + 7) + 1;
                int end   = json.indexOf("\"", start);
                if (start > 0 && end > start) {
                    holidays.add(json.substring(start, end));
                }
                idx = end + 1;
            }

        } catch (Exception e) {
            System.err.println("Erreur getAllHolidaysOfYear : " + e.getMessage());
        }
        return holidays;
    }
}