package textanalyzer.stats;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import textanalyzer.model.Sentence;
import textanalyzer.model.TextDocument;
import textanalyzer.model.WordLists;

/**
 * Negation-aware sentiment scoring.
 *
 * <p>Every word of a sentence is checked against the positive and negative lists. If a negation
 * ("not", "never", "no", "hardly" or any word ending in n't) stands within the 2 words before the
 * sentiment word, its polarity is flipped. The look-behind window never leaves the sentence.
 */
public final class Sentiment {

    private static final Set<String> NEGATIONS = Set.of("not", "never", "no", "hardly");
    private static final int WINDOW = 2;

    private Sentiment() {
    }

    /** One detected signal: the phrase as it appears in the text and its score (+1 or -1). */
    public record Signal(String phrase, int score, boolean negated) {
    }

    public record Result(List<Signal> positive, List<Signal> negative, int net) {
        public String label() {
            if (net > 0) return "POSITIVE";
            if (net < 0) return "NEGATIVE";
            return "NEUTRAL";
        }
    }

    public static Result analyze(TextDocument doc, WordLists lists) {
        List<Signal> positive = new ArrayList<>();
        List<Signal> negative = new ArrayList<>();
        for (Sentence s : doc.sentences()) {
            List<String> w = s.words();
            for (int i = 0; i < w.size(); i++) {
                int polarity = 0;
                if (lists.positive().contains(w.get(i))) {
                    polarity = 1;
                } else if (lists.negative().contains(w.get(i))) {
                    polarity = -1;
                }
                if (polarity == 0) {
                    continue;
                }
                int negationAt = findNegation(w, i);
                boolean negated = negationAt >= 0;
                if (negated) {
                    polarity = -polarity;
                }
                String phrase = negated ? String.join(" ", w.subList(negationAt, i + 1)) : w.get(i);
                Signal signal = new Signal(phrase, polarity, negated);
                (polarity > 0 ? positive : negative).add(signal);
            }
        }
        return new Result(positive, negative, positive.size() - negative.size());
    }

    /** Index of the nearest negation within WINDOW words before position i, or -1. */
    private static int findNegation(List<String> words, int i) {
        for (int back = 1; back <= WINDOW && i - back >= 0; back++) {
            String candidate = words.get(i - back);
            if (NEGATIONS.contains(candidate) || candidate.endsWith("n't")) {
                return i - back;
            }
        }
        return -1;
    }
}
