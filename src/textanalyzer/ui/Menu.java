package textanalyzer.ui;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import textanalyzer.io.ResourceReader;
import textanalyzer.model.TextDocument;
import textanalyzer.model.WordLists;
import textanalyzer.nlp.DocumentParser;
import textanalyzer.report.ReportBuilder;
import textanalyzer.stats.BasicStats;
import textanalyzer.stats.Kwic;
import textanalyzer.stats.NGrams;
import textanalyzer.stats.Readability;
import textanalyzer.stats.Sentiment;
import textanalyzer.stats.Vocabulary;

/** The interactive console menu. */
public final class Menu {

    private static final String REPORT_FILE = "analysis_report.txt";

    private final Scanner in;
    private final WordLists lists;
    private final DocumentParser parser;
    private TextDocument doc;

    public Menu(Scanner in, WordLists lists) {
        this.in = in;
        this.lists = lists;
        this.parser = new DocumentParser(lists);
    }

    /** Runs the menu. {@code firstPath} may be null: then the user is asked for it. */
    public void run(String firstPath) {
        doc = firstPath != null ? load(firstPath) : askForFile();
        if (doc == null) {
            System.out.println("No file loaded. Goodbye!");
            return;
        }
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.hasNextLine() ? in.nextLine().trim() : "0";
            running = handle(choice);
        }
        System.out.println("Goodbye!");
    }

    private boolean handle(String choice) {
        switch (choice) {
            case "1" -> System.out.println("Total words: " + BasicStats.totalWords(doc));
            case "2" -> System.out.println("Unique words: " + BasicStats.uniqueWords(doc));
            case "3" -> System.out.printf(Locale.US, "Average word length: %.2f letters%n",
                    BasicStats.averageWordLength(doc));
            case "4" -> System.out.println("Sentences: " + BasicStats.sentenceCount(doc));
            case "5" -> showFrequent();
            case "6" -> System.out.println("Longest word: " + orNone(BasicStats.longestWord(doc)));
            case "7" -> System.out.println("Shortest word: " + orNone(BasicStats.shortestWord(doc)));
            case "8" -> System.out.print(ReportBuilder.rhythm(doc, lists));
            case "9" -> showReadability();
            case "10" -> showVocabulary();
            case "11" -> showNGrams();
            case "12" -> showSentiment();
            case "13" -> showKwic();
            case "14" -> saveReport();
            case "15" -> {
                TextDocument next = askForFile();
                if (next != null) {
                    doc = next;
                }
            }
            case "0" -> {
                return false;
            }
            default -> System.out.println("Unknown option. Please enter a number from the menu.");
        }
        return true;
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== TEXT ANALYZER ==========");
        System.out.println(" 1. Total word count");
        System.out.println(" 2. Unique word count");
        System.out.println(" 3. Average word length");
        System.out.println(" 4. Sentence count");
        System.out.println(" 5. Most frequent words");
        System.out.println(" 6. Longest word");
        System.out.println(" 7. Shortest word");
        System.out.println(" 8. Rhythm profile (custom feature)");
        System.out.println(" 9. Readability (Flesch, Flesch-Kincaid)");
        System.out.println("10. Vocabulary richness (TTR) and keywords");
        System.out.println("11. Repeated phrases (2-grams, 3-grams)");
        System.out.println("12. Sentiment with negation");
        System.out.println("13. KWIC concordance (bonus)");
        System.out.println("14. Save full report to " + REPORT_FILE);
        System.out.println("15. Load another file");
        System.out.println(" 0. Exit");
        System.out.print("Your choice: ");
    }

    private TextDocument askForFile() {
        System.out.print("Enter the path of a text file: ");
        if (!in.hasNextLine()) {
            return null;
        }
        return load(in.nextLine().trim());
    }

    private TextDocument load(String path) {
        try {
            TextDocument d = parser.parse(path, ResourceReader.readText(path));
            System.out.println("Loaded " + path + ": " + d.wordCount() + " words, " + d.sentenceCount() + " sentences.");
            return d;
        } catch (IOException e) {
            System.out.println("Cannot read \"" + path + "\": " + e.getMessage());
            return null;
        }
    }

    private void showFrequent() {
        List<Map.Entry<String, Integer>> top = BasicStats.top(BasicStats.frequencies(doc.words()), 10);
        if (top.isEmpty()) {
            System.out.println("There are no words.");
            return;
        }
        System.out.println("Most frequent words (stop-words included):");
        for (Map.Entry<String, Integer> e : top) {
            System.out.printf("  %-12s %d%n", e.getKey(), e.getValue());
        }
    }

    private void showReadability() {
        Readability.Scores r = Readability.compute(doc);
        System.out.println("Estimated syllables: " + r.syllables());
        System.out.printf(Locale.US, "Words per sentence: %.2f, syllables per word: %.2f%n",
                r.wordsPerSentence(), r.syllablesPerWord());
        System.out.printf(Locale.US, "Flesch Reading Ease: %.2f / 100 (%s)%n", r.readingEase(), r.band());
        System.out.printf(Locale.US, "Flesch-Kincaid Grade Level: %.2f%n", r.gradeLevel());
    }

    private void showVocabulary() {
        System.out.printf(Locale.US, "Unique words: %d of %d%n", BasicStats.uniqueWords(doc), doc.wordCount());
        System.out.printf(Locale.US, "Vocabulary richness (TTR): %.2f%%%n", Vocabulary.typeTokenRatio(doc));
        System.out.println("Top keywords (stop-words removed):");
        List<Map.Entry<String, Integer>> kw = Vocabulary.keywords(doc, lists.stopWords(), 10);
        if (kw.isEmpty()) {
            System.out.println("  none");
        }
        for (Map.Entry<String, Integer> e : kw) {
            System.out.printf("  %-12s %d%n", e.getKey(), e.getValue());
        }
    }

    private void showNGrams() {
        for (int n = 2; n <= 3; n++) {
            System.out.println("Repeated " + n + "-grams:");
            List<Map.Entry<String, Integer>> grams = NGrams.repeated(doc, lists.stopWords(), n, 2, 10);
            if (grams.isEmpty()) {
                System.out.println("  none");
            }
            for (Map.Entry<String, Integer> e : grams) {
                System.out.printf("  \"%s\" (%d)%n", e.getKey(), e.getValue());
            }
        }
    }

    private void showSentiment() {
        Sentiment.Result r = Sentiment.analyze(doc, lists);
        System.out.println("Positive signals: " + r.positive().size());
        for (Sentiment.Signal s : r.positive()) {
            System.out.println("  \"" + s.phrase() + "\" (+1" + (s.negated() ? ", negated" : "") + ")");
        }
        System.out.println("Negative signals: " + r.negative().size());
        for (Sentiment.Signal s : r.negative()) {
            System.out.println("  \"" + s.phrase() + "\" (-1" + (s.negated() ? ", negated" : "") + ")");
        }
        System.out.printf(Locale.US, "Net sentiment score: %+d (%s)%n", r.net(), r.label());
    }

    private void showKwic() {
        System.out.print("Word to search: ");
        String target = in.hasNextLine() ? in.nextLine().trim() : "";
        if (target.isEmpty()) {
            System.out.println("Nothing to search.");
            return;
        }
        List<String> lines = Kwic.search(doc, target);
        if (lines.isEmpty()) {
            System.out.println("\"" + target + "\" was not found.");
            return;
        }
        System.out.println(lines.size() + " occurrence(s):");
        lines.forEach(System.out::println);
    }

    private void saveReport() {
        try {
            ResourceReader.writeText(REPORT_FILE, ReportBuilder.build(doc, lists));
            System.out.println("Report saved to " + REPORT_FILE);
        } catch (IOException e) {
            System.out.println("Cannot save the report: " + e.getMessage());
        }
    }

    private static String orNone(String s) {
        return s == null ? "(no words)" : s;
    }
}
