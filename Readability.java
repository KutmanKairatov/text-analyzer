package textanalyzer.stats;

import textanalyzer.model.TextDocument;
import textanalyzer.nlp.SyllableCounter;

/** Flesch Reading Ease and Flesch-Kincaid Grade Level. */
public final class Readability {

    private Readability() {
    }

    public record Scores(int syllables, double wordsPerSentence, double syllablesPerWord,
                         double readingEase, double gradeLevel, String band) {
    }

    public static Scores compute(TextDocument doc) {
        int syllables = 0;
        for (String w : doc.words()) {
            syllables += SyllableCounter.count(w);
        }
        if (doc.wordCount() == 0 || doc.sentenceCount() == 0) {
            return new Scores(syllables, 0, 0, 0, 0, "n/a");
        }
        double wps = (double) doc.wordCount() / doc.sentenceCount();
        double spw = (double) syllables / doc.wordCount();
        double ease = 206.835 - 1.015 * wps - 84.6 * spw;
        double grade = 0.39 * wps + 11.8 * spw - 15.59;
        return new Scores(syllables, wps, spw, ease, grade, band(ease));
    }

    static String band(double ease) {
        if (ease >= 90) return "Very Easy";
        if (ease >= 80) return "Easy";
        if (ease >= 70) return "Fairly Easy";
        if (ease >= 60) return "Standard";
        if (ease >= 50) return "Fairly Difficult";
        if (ease >= 30) return "Difficult";
        return "Very Confusing";
    }
}
