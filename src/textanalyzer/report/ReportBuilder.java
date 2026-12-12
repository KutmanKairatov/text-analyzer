package textanalyzer.report;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import textanalyzer.model.TextDocument;
import textanalyzer.model.WordLists;
import textanalyzer.stats.BasicStats;
import textanalyzer.stats.NGrams;
import textanalyzer.stats.Readability;
import textanalyzer.stats.RhythmProfile;
import textanalyzer.stats.Sentiment;
import textanalyzer.stats.Vocabulary;

/** Builds the full text report (menu option 14, file analysis_report.txt). */
public final class ReportBuilder {

    /** Numbers in the structural sections end at this column, so the report lines up. */
    private static final int VALUE_COLUMN = 32;

    private ReportBuilder() {
    }

    public static String build(TextDocument doc, WordLists lists) {
        Readability.Scores r = Readability.compute(doc);
        Sentiment.Result sentiment = Sentiment.analyze(doc, lists);
        StringBuilder sb = new StringBuilder();
        sb.append("=== TEXT ANALYSIS REPORT ===\n");
        sb.append("Source File: ").append(doc.source()).append("\n\n");

        sb.append("--- 1. STRUCTURAL METRICS ---\n");
        row(sb, "Characters (with spaces):", String.valueOf(doc.charsWithSpaces()), "");
        row(sb, "Characters (no spaces):", String.valueOf(doc.charsWithoutSpaces()), "");
        row(sb, "Alphabetic Words:", String.valueOf(doc.wordCount()), "");
        row(sb, "Numeric Tokens:", String.valueOf(doc.numbers().size()),
                doc.numbers().isEmpty() ? "" : " (" + String.join(", ", doc.numbers()) + ")");
        row(sb, "Sentences:", String.valueOf(doc.sentenceCount()), "");
        row(sb, "Avg. Sentence Length:", fmt(r.wordsPerSentence()), " words");

        sb.append("\n--- 2. READABILITY & VOCABULARY ---\n");
        row(sb, "Estimated Syllables:", String.valueOf(r.syllables()), "");
        row(sb, "Flesch Reading Ease:", fmt(r.readingEase()), " / 100 (" + r.band() + ")");
        row(sb, "Flesch-Kincaid Grade:", fmt(r.gradeLevel()), "");
        row(sb, "Unique Words:", String.valueOf(BasicStats.uniqueWords(doc)), "");
        row(sb, "Vocabulary Richness (TTR):", fmt(Vocabulary.typeTokenRatio(doc)), "%");

        sb.append("\n--- 3. TOP KEYWORDS & PHRASES (EXCLUDING STOP-WORDS) ---\n");
        sb.append("Top Words:    ").append(counts(Vocabulary.keywords(doc, lists.stopWords(), 5), false)).append('\n');
        sb.append("Top 2-Grams:  ")
                .append(counts(NGrams.repeated(doc, lists.stopWords(), 2, 2, 5), true)).append('\n');
        sb.append("Top 3-Grams:  ")
                .append(counts(NGrams.repeated(doc, lists.stopWords(), 3, 2, 5), true)).append('\n');

        sb.append("\n--- 4. SENTIMENT & TONE ANALYSIS ---\n");
        sb.append("Positive Signals: ").append(signals(sentiment.positive())).append('\n');
        sb.append("Negative Signals: ").append(signals(sentiment.negative())).append('\n');
        sb.append(String.format(Locale.US, "Net Sentiment Score: %+d (%s)%n", sentiment.net(), sentiment.label()));

        sb.append("\n--- 5. RHYTHM PROFILE (custom feature) ---\n");
        sb.append(rhythm(doc, lists));
        return sb.toString();
    }

    /** The text of the custom feature, shared by the report and menu option 8. */
    public static String rhythm(TextDocument doc, WordLists lists) {
        RhythmProfile.Profile p = RhythmProfile.compute(doc, lists.stopWords());
        StringBuilder sb = new StringBuilder();
        sb.append("Reading time (200 wpm):   ").append(RhythmProfile.duration(p.readingSeconds())).append('\n');
        sb.append("Speaking time (130 wpm):  ").append(RhythmProfile.duration(p.speakingSeconds())).append('\n');
        sb.append(String.format(Locale.US, "Lexical density:          %.2f%% content words%n", p.lexicalDensity()));
        sb.append("Words used only once:     ").append(p.hapax()).append('\n');
        if (p.longest() != null) {
            sb.append("Longest sentence:         ").append(p.longest().wordCount()).append(" words\n");
            sb.append("Shortest sentence:        ").append(p.shortest().wordCount()).append(" words\n");
        }
        sb.append("Sentence length histogram:\n");
        List<String> labels = RhythmProfile.bucketLabels();
        for (int i = 0; i < labels.size(); i++) {
            sb.append(String.format("  %-12s %s %d%n", labels.get(i), "#".repeat(p.histogram()[i]), p.histogram()[i]));
        }
        return sb.toString();
    }

    private static void row(StringBuilder sb, String label, String value, String suffix) {
        int gap = Math.max(1, VALUE_COLUMN - label.length() - value.length());
        sb.append(label).append(" ".repeat(gap)).append(value).append(suffix).append('\n');
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private static String counts(List<Map.Entry<String, Integer>> entries, boolean quote) {
        if (entries.isEmpty()) {
            return "none";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : entries) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            String key = quote ? "\"" + e.getKey() + "\"" : e.getKey();
            sb.append(key).append(" (").append(e.getValue()).append(')');
        }
        return sb.toString();
    }

    private static String signals(List<Sentiment.Signal> list) {
        if (list.isEmpty()) {
            return "None";
        }
        StringBuilder sb = new StringBuilder();
        for (Sentiment.Signal s : list) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append('"').append(s.phrase()).append("\" (").append(s.score() > 0 ? "+1" : "-1")
                    .append(s.negated() ? ", negated" : "").append(')');
        }
        return sb.toString();
    }
}
