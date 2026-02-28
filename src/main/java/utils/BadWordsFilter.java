package utils;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class BadWordsFilter {

    // Liste des mauvais mots à filtrer (à personnaliser selon vos besoins)
    private static final List<String> BAD_WORDS = Arrays.asList(
            "merde", "putain", "connard", "salope", "enculé",
            "fuck", "shit", "bitch", "asshole", "damn",
            "nègre", "bougnoule", "sale", "pd", "pédé",
            // Ajoutez d'autres mots selon vos besoins
            "insulte1", "insulte2", "grosmot"
    );

    // Patterns pour détecter les tentatives de contournement
    private static final List<Pattern> EVASION_PATTERNS = Arrays.asList(
            Pattern.compile("m[3e]rd[3e]", Pattern.CASE_INSENSITIVE),
            Pattern.compile("p[uù]t[a@]in", Pattern.CASE_INSENSITIVE),
            Pattern.compile("c[o0]nn[a@]rd", Pattern.CASE_INSENSITIVE),
            Pattern.compile("f[uù]ck", Pattern.CASE_INSENSITIVE),
            Pattern.compile("b[i1]tch", Pattern.CASE_INSENSITIVE)
    );

    /**
     * Vérifie si le texte contient des mauvais mots
     * @param text Le texte à vérifier
     * @return true si des mauvais mots sont détectés
     */
    public static boolean containsBadWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }

        String lowerText = text.toLowerCase();

        // Vérification directe des mots
        for (String badWord : BAD_WORDS) {
            if (lowerText.contains(badWord.toLowerCase())) {
                return true;
            }
        }

        // Vérification des patterns d'évasion
        for (Pattern pattern : EVASION_PATTERNS) {
            if (pattern.matcher(lowerText).find()) {
                return true;
            }
        }

        // Vérification par mots individuels
        String[] words = lowerText.split("\\s+");
        for (String word : words) {
            // Nettoyer le mot des caractères spéciaux
            String cleanWord = word.replaceAll("[^a-zA-Z0-9]", "");

            for (String badWord : BAD_WORDS) {
                if (cleanWord.contains(badWord)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Censure les mauvais mots dans le texte
     * @param text Le texte à censurer
     * @return Texte avec mots censurés
     */
    public static String censorBadWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return text;
        }

        String censored = text;

        // Remplacer chaque mauvais mot par des étoiles
        for (String badWord : BAD_WORDS) {
            String replacement = "*".repeat(badWord.length());
            censored = censored.replaceAll("(?i)" + Pattern.quote(badWord), replacement);
        }

        return censored;
    }

    /**
     * Obtient la liste des mauvais mots trouvés
     * @param text Le texte à analyser
     * @return Liste des mauvais mots détectés
     */
    public static List<String> getFoundBadWords(String text) {
        return BAD_WORDS.stream()
                .filter(word -> text.toLowerCase().contains(word.toLowerCase()))
                .toList();
    }
}