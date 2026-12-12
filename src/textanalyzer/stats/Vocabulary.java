package textanalyzer.stats;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import textanalyzer.model.TextDocument;

/** Type-Token Ratio and stop-word-free keywords. */
public final class Vocabulary {

    private Vocabulary() {
    }

    /** TTR in percent: unique words / total words * 100 (0 for an empty text). */
    public static double typeTokenRatio(TextDocument doc) {
        if (doc.wordCount() == 0) {
            return 0;
        }
        return 100.0 * BasicStats.uniqueWords(doc) / doc.wordCount();
    }

    public static List<Map.Entry<String, Integer>> keywords(TextDocument doc, Set<String> stopWords, int limit) {
        Map<String, Integer> freq = new LinkedHashMap<>();
        for (String w : doc.words()) {
            if (!stopWords.contains(w)) {
                freq.merge(w, 1, Integer::sum);
            }
        }
        return BasicStats.top(freq, limit);
    }

    /** Words that occur exactly once (hapax legomena). */
    public static int hapaxCount(TextDocument doc) {
        int n = 0;
        for (int c : BasicStats.frequencies(doc.words()).values()) {
            if (c == 1) {
                n++;
            }
        }
        return n;
    }
}
