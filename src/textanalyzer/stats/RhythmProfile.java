package textanalyzer.stats;

import java.util.List;
import java.util.Set;
import textanalyzer.model.Sentence;
import textanalyzer.model.TextDocument;

/**
 * Custom student feature (menu option 8): the "rhythm profile" of a text.
 * It shows how the text feels to read: reading and speaking time, lexical density,
 * words used only once, the longest and shortest sentence, and a histogram of sentence lengths.
 */
public final class RhythmProfile {

    private static final int READING_WPM = 200;
    private static final int SPEAKING_WPM = 130;
    /** Upper limits of the histogram buckets; the last bucket is open-ended. */
    private static final int[] LIMITS = {5, 10, 15, 20};

    private RhythmProfile() {
    }

    public record Profile(double readingSeconds, double speakingSeconds, double lexicalDensity,
                          int hapax, Sentence longest, Sentence shortest, int[] histogram) {
    }

    public static Profile compute(TextDocument doc, Set<String> stopWords) {
        int content = 0;
        for (String w : doc.words()) {
            if (!stopWords.contains(w)) {
                content++;
            }
        }
        double density = doc.wordCount() == 0 ? 0 : 100.0 * content / doc.wordCount();
        int[] hist = new int[LIMITS.length + 1];
        Sentence longest = null;
        Sentence shortest = null;
        for (Sentence s : doc.sentences()) {
            hist[bucket(s.wordCount())]++;
            if (longest == null || s.wordCount() > longest.wordCount()) longest = s;
            if (shortest == null || s.wordCount() < shortest.wordCount()) shortest = s;
        }
        return new Profile(60.0 * doc.wordCount() / READING_WPM, 60.0 * doc.wordCount() / SPEAKING_WPM,
                density, Vocabulary.hapaxCount(doc), longest, shortest, hist);
    }

    static int bucket(int words) {
        for (int i = 0; i < LIMITS.length; i++) {
            if (words <= LIMITS[i]) {
                return i;
            }
        }
        return LIMITS.length;
    }

    public static List<String> bucketLabels() {
        return List.of("1-5 words", "6-10 words", "11-15 words", "16-20 words", "21+ words");
    }

    public static String duration(double seconds) {
        long s = Math.round(seconds);
        return s < 60 ? s + " sec" : (s / 60) + " min " + (s % 60) + " sec";
    }
}
