package textanalyzer.stats;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import textanalyzer.model.Sentence;
import textanalyzer.model.TextDocument;

/** Repeated 2-word and 3-word phrases. Phrases never cross a sentence boundary. */
public final class NGrams {

    private NGrams() {
    }

    /**
     * @param n        phrase length (2 or 3)
     * @param minCount smallest number of repeats to report (2 = "repeated")
     */
    public static List<Map.Entry<String, Integer>> repeated(TextDocument doc, Set<String> stopWords,
                                                            int n, int minCount, int limit) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Sentence s : doc.sentences()) {
            List<String> w = s.words();
            for (int i = 0; i + n <= w.size(); i++) {
                List<String> gram = w.subList(i, i + n);
                if (allStopWords(gram, stopWords)) {
                    continue; // "of the", "it was" say nothing
                }
                counts.merge(String.join(" ", gram), 1, Integer::sum);
            }
        }
        counts.values().removeIf(c -> c < minCount);
        return BasicStats.top(counts, limit);
    }

    private static boolean allStopWords(List<String> gram, Set<String> stopWords) {
        for (String g : gram) {
            if (!stopWords.contains(g)) {
                return false;
            }
        }
        return true;
    }
}
