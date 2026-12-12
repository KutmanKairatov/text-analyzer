package textanalyzer.stats;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import textanalyzer.model.TextDocument;

/** Menu options 1-7: counts, average length, extremes and raw word frequencies. */
public final class BasicStats {

    private BasicStats() {
    }

    public static int totalWords(TextDocument doc) {
        return doc.wordCount();
    }

    public static int uniqueWords(TextDocument doc) {
        return new java.util.HashSet<>(doc.words()).size();
    }

    public static double averageWordLength(TextDocument doc) {
        if (doc.words().isEmpty()) {
            return 0;
        }
        int letters = 0;
        for (String w : doc.words()) {
            letters += w.length();
        }
        return (double) letters / doc.wordCount();
    }

    public static int sentenceCount(TextDocument doc) {
        return doc.sentenceCount();
    }

    /** Word frequencies in order of first appearance. */
    public static Map<String, Integer> frequencies(List<String> words) {
        Map<String, Integer> freq = new LinkedHashMap<>();
        for (String w : words) {
            freq.merge(w, 1, Integer::sum);
        }
        return freq;
    }

    /** The most frequent entries: higher count first, ties keep the order of first appearance. */
    public static List<Map.Entry<String, Integer>> top(Map<String, Integer> freq, int limit) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(freq.entrySet());
        entries.sort((a, b) -> Integer.compare(b.getValue(), a.getValue())); // stable sort keeps insertion order
        return entries.subList(0, Math.min(limit, entries.size()));
    }

    /** First longest word, or null for an empty text. */
    public static String longestWord(TextDocument doc) {
        String best = null;
        for (String w : doc.words()) {
            if (best == null || w.length() > best.length()) {
                best = w;
            }
        }
        return best;
    }

    /** First shortest word, or null for an empty text. */
    public static String shortestWord(TextDocument doc) {
        String best = null;
        for (String w : doc.words()) {
            if (best == null || w.length() < best.length()) {
                best = w;
            }
        }
        return best;
    }
}
