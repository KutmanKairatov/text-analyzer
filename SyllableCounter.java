package textanalyzer.nlp;

import java.util.Locale;

/**
 * Heuristic syllable counter.
 * <ol>
 *   <li>count groups of consecutive vowels (a e i o u y);</li>
 *   <li>subtract one for a silent final -e, except in -le after a consonant (table, apple);</li>
 *   <li>subtract one for a silent -ed after a consonant other than t or d (reviewed, jumped);</li>
 *   <li>every word has at least one syllable.</li>
 * </ol>
 */
public final class SyllableCounter {

    private SyllableCounter() {
    }

    public static int count(String word) {
        String w = word.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
        if (w.isEmpty()) {
            return 1;
        }
        int groups = 0;
        boolean inVowels = false;
        for (int i = 0; i < w.length(); i++) {
            boolean vowel = isVowel(w.charAt(i));
            if (vowel && !inVowels) {
                groups++;
            }
            inVowels = vowel;
        }
        int n = w.length();
        if (w.endsWith("e")) {
            boolean consonantLe = w.endsWith("le") && n > 2 && !isVowel(w.charAt(n - 3));
            if (!consonantLe) {
                groups--;
            }
        } else if (w.endsWith("ed") && n > 2) {
            char before = w.charAt(n - 3);
            if (!isVowel(before) && before != 't' && before != 'd') {
                groups--;
            }
        }
        return Math.max(1, groups);
    }

    private static boolean isVowel(char c) {
        return "aeiouy".indexOf(c) >= 0;
    }
}
