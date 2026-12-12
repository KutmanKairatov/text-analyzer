package textanalyzer;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import textanalyzer.io.ResourceReader;
import textanalyzer.model.TextDocument;
import textanalyzer.model.WordLists;
import textanalyzer.nlp.DocumentParser;
import textanalyzer.nlp.SentenceSegmenter;
import textanalyzer.nlp.SyllableCounter;
import textanalyzer.nlp.Tokenizer;
import textanalyzer.report.ReportBuilder;
import textanalyzer.stats.BasicStats;
import textanalyzer.stats.Kwic;
import textanalyzer.stats.NGrams;
import textanalyzer.stats.Readability;
import textanalyzer.stats.Sentiment;
import textanalyzer.stats.Vocabulary;

/**
 * A tiny self-made test runner (no JUnit needed, so it works offline).
 * Run from the project root: ./test.sh   or   java -cp out textanalyzer.Tests
 */
public final class Tests {

    private static WordLists lists;
    private static DocumentParser parser;
    private static int passed;
    private static int failed;

    public static void main(String[] args) throws IOException {
        lists = ResourceReader.loadWordLists("data");
        parser = new DocumentParser(lists);

        System.out.println("-- Sentence segmentation");
        segmentation();
        System.out.println("-- Tokens");
        tokens();
        System.out.println("-- Syllables and readability");
        syllables();
        readability();
        System.out.println("-- Vocabulary, keywords, n-grams");
        vocabulary();
        System.out.println("-- Sentiment");
        sentiment();
        System.out.println("-- Basic statistics, KWIC, edge cases");
        basics();
        edgeCases();
        System.out.println("-- Sample report");
        sampleReport();

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------- segmentation

    private static List<String> split(String text) {
        return new SentenceSegmenter(lists).split(text);
    }

    private static void segmentation() {
        check("sample text gives 3 sentences", 3,
                split("Dr. Smith reviewed the 2.5 million budget report! Was the final plan clear? "
                        + "Yes, the plan was clear, and the team was not worried.").size());
        check("title abbreviations do not split", 1, split("Mr. and Mrs. Brown met Prof. Green and Ms. White.").size());
        check("e.g. and i.e. do not split", 1, split("Use a fruit, e.g. an apple, or a vegetable, i.e. a carrot.").size());
        check("U.S. inside a sentence", 1, split("The U.S. economy grew last year.").size());
        check("U.S. at the end before a capital", 2, split("He moved to the U.S. Later he came back.").size());
        check("decimal number", 1, split("The value is 3.14159 and the version is 1.2.3 today.").size());
        check("ellipsis does not split", 1, split("Well... I am not sure.").size());
        check("ellipsis character", 1, split("Well… I am not sure.").size());
        check("ellipsis at the end", 1, split("I am not sure...").size());
        check("?!, ?? and !!!", 3, split("Really?! Yes!!! Why??").size());
        check("initials", 1, split("J. K. Rowling wrote the books.").size());
        check("etc. before a capital ends the sentence", 2, split("We bought pens, paper, etc. Then we left.").size());
        check("etc. before a lower-case word", 1, split("We bought pens, paper, etc. and left.").size());
        check("month abbreviation before a number", 1, split("The test is on Jan. 5 in the hall.").size());
        check("blank line ends a sentence", 2, split("First line without a dot\n\nSecond line").size());
        check("missing final period", 2, split("It works. It really does").size());
        check("quote after the period", 2, split("He said \"stop.\" Then he left.").size());
    }

    private static void tokens() {
        Tokenizer.Tokens t = Tokenizer.tokenize("The 2.5 million don't cost 1,000 or v1.2.3 dollars.");
        check("words", List.of("the", "million", "don't", "cost", "or", "v", "dollars"), t.words());
        check("numbers", List.of("2.5", "1,000", "1.2.3"), t.numbers());
    }

    // ---------------------------------------------------------------- syllables, readability

    private static void syllables() {
        check("table (-le is kept)", 2, SyllableCounter.count("table"));
        check("apple", 2, SyllableCounter.count("apple"));
        check("make (silent e)", 1, SyllableCounter.count("make"));
        check("queue (one vowel group)", 1, SyllableCounter.count("queue"));
        check("the (minimum 1)", 1, SyllableCounter.count("the"));
        check("Dr (no vowels, minimum 1)", 1, SyllableCounter.count("Dr"));
        check("beautiful", 3, SyllableCounter.count("beautiful"));
        check("reviewed (silent -ed)", 2, SyllableCounter.count("reviewed"));
        check("wanted (-ted is a syllable)", 2, SyllableCounter.count("wanted"));
        check("worried", 2, SyllableCounter.count("worried"));
        check("readability", 5, SyllableCounter.count("readability"));
    }

    private static void readability() {
        TextDocument d = sample();
        Readability.Scores r = Readability.compute(d);
        check("sample syllables", 29, r.syllables());
        checkNear("Flesch Reading Ease", 92.375, r.readingEase(), 0.01);
        checkNear("Flesch-Kincaid Grade", 2.28, r.gradeLevel(), 0.01);
        check("band", "Very Easy", r.band());
        check("empty text does not divide by zero", 0.0, Readability.compute(doc("")).readingEase());
    }

    // ---------------------------------------------------------------- vocabulary

    private static void vocabulary() {
        TextDocument d = doc("The cat sat. The cat ran. A dog sat.");
        check("unique words are case-insensitive", 2, BasicStats.uniqueWords(doc("Was it? was it!")));
        checkNear("TTR", 100.0 * 6 / 9, Vocabulary.typeTokenRatio(d), 0.001);
        List<Map.Entry<String, Integer>> kw = Vocabulary.keywords(d, lists.stopWords(), 3);
        check("top keyword is cat", "cat", kw.get(0).getKey());
        check("stop words are removed", false, Vocabulary.keywords(d, lists.stopWords(), 10)
                .stream().anyMatch(e -> e.getKey().equals("the")));
        check("ties keep the order of first appearance", "sat", kw.get(1).getKey());

        TextDocument g = doc("The red car stopped. I saw the red car again. The blue car left.");
        check("repeated 2-gram", true, NGrams.repeated(g, lists.stopWords(), 2, 2, 5).stream().anyMatch(e -> e.getKey().equals("red car") && e.getValue() == 2));
        check("repeated 3-gram", "the red car", NGrams.repeated(g, lists.stopWords(), 3, 2, 5).get(0).getKey());
        check("n-grams do not cross sentences", 0,
                NGrams.repeated(doc("It was big. Big was it. Big. Was big it"), lists.stopWords(), 3, 2, 5).size());
        check("stop-word-only phrases are skipped", 0,
                NGrams.repeated(doc("Of the people. Of the world."), lists.stopWords(), 2, 2, 5).size());
    }

    // ---------------------------------------------------------------- sentiment

    private static void sentiment() {
        Sentiment.Result sample = Sentiment.analyze(sample(), lists);
        check("sample net score", 3, sample.net());
        check("sample is positive", "POSITIVE", sample.label());
        check("negated phrase", "not worried", sample.positive().get(2).phrase());

        check("not good is negative", -1, Sentiment.analyze(doc("The food was not good."), lists).net());
        check("negation 2 words away still counts", -1, Sentiment.analyze(doc("It is not really good."), lists).net());
        check("negation 3 words away is ignored", 1, Sentiment.analyze(doc("It is not at all good."), lists).net());
        check("never + negative flips to positive", 1, Sentiment.analyze(doc("This is never boring."), lists).net());
        check("hardly", -1, Sentiment.analyze(doc("It is hardly great."), lists).net());
        check("no", -1, Sentiment.analyze(doc("It has no good ideas."), lists).net());
        check("contraction n't", -1, Sentiment.analyze(doc("It isn't good."), lists).net());
        check("negation does not cross a sentence", 1, Sentiment.analyze(doc("I did not go. Good day."), lists).net());
        check("neutral text", "NEUTRAL", Sentiment.analyze(doc("The table has four legs."), lists).label());
        check("mixed text", 0, Sentiment.analyze(doc("Good food. Bad service."), lists).net());
    }

    // ---------------------------------------------------------------- basics, KWIC, edge cases

    private static void basics() {
        TextDocument d = sample();
        check("total words", 23, BasicStats.totalWords(d));
        check("unique words", 16, BasicStats.uniqueWords(d));
        checkNear("average word length", 4.2609, BasicStats.averageWordLength(d), 0.001);
        check("sentences", 3, BasicStats.sentenceCount(d));
        check("longest word (first of equals)", "reviewed", BasicStats.longestWord(d));
        check("shortest word (first of equals)", "dr", BasicStats.shortestWord(d));
        check("most frequent word", "the", BasicStats.top(BasicStats.frequencies(d.words()), 1).get(0).getKey());
        check("numbers are kept apart", List.of("2.5"), d.numbers());

        TextDocument k = doc("We saw the cat. The cat sat on the mat near the door of the old house.");
        List<String> lines = Kwic.search(k, "CAT");
        check("KWIC finds 2 occurrences, ignoring case", 2, lines.size());
        check("KWIC shows 4 words on the right", true, lines.get(1).endsWith("[cat]  sat on the mat"));
        check("KWIC for a missing word", 0, Kwic.search(k, "dog").size());
    }

    private static void edgeCases() {
        TextDocument empty = doc("");
        check("empty: words", 0, empty.wordCount());
        check("empty: sentences", 0, empty.sentenceCount());
        check("empty: longest word", null, BasicStats.longestWord(empty));
        checkNear("empty: average word length", 0.0, BasicStats.averageWordLength(empty), 0.0001);
        checkNear("empty: TTR", 0.0, Vocabulary.typeTokenRatio(empty), 0.0001);
        check("empty: report is built", true, ReportBuilder.build(empty, lists).contains("Sentences:                     0"));

        TextDocument one = doc("Hello");
        check("one word without punctuation", 1, one.sentenceCount());
        check("only punctuation is not a sentence", 0, doc("...  ?! ...").sentenceCount());
        check("only numbers", 1, doc("3.14").numbers().size());
        check("text without punctuation is one sentence", 1, doc("no punctuation at all here").sentenceCount());
        check("Windows line breaks", 1, doc("One\r\ntwo\r\nthree.").sentenceCount());
    }

    private static void sampleReport() throws IOException {
        String report = ReportBuilder.build(sample(), lists);
        check("characters with spaces", true, report.contains("Characters (with spaces):    130"));
        check("characters without spaces", true, report.contains("Characters (no spaces):      107"));
        check("alphabetic words", true, report.contains("Alphabetic Words:             23"));
        check("numeric tokens", true, report.contains("Numeric Tokens:                1 (2.5)"));
        check("average sentence length", true, report.contains("Avg. Sentence Length:       7.67 words"));
        check("syllables", true, report.contains("Estimated Syllables:          29"));
        check("reading ease", true, report.contains("Flesch Reading Ease:       92.38 / 100 (Very Easy)"));
        check("grade", true, report.contains("Flesch-Kincaid Grade:       2.28"));
        check("sentiment line", true, report.contains("\"not worried\" (+1, negated)"));
        check("net score", true, report.contains("Net Sentiment Score: +3 (POSITIVE)"));
    }

    // ---------------------------------------------------------------- helpers

    private static TextDocument sample() {
        try {
            return parser.parse("article_input.txt", ResourceReader.readText("article_input.txt"));
        } catch (IOException e) {
            throw new IllegalStateException("article_input.txt not found. Run the tests from the project root.", e);
        }
    }

    private static TextDocument doc(String text) {
        return parser.parse("test", text);
    }

    private static void check(String name, Object expected, Object actual) {
        boolean ok = expected == null ? actual == null : expected.equals(actual);
        record(name, ok, expected, actual);
    }

    private static void checkNear(String name, double expected, double actual, double tolerance) {
        record(name, Math.abs(expected - actual) <= tolerance, expected, actual);
    }

    private static void record(String name, boolean ok, Object expected, Object actual) {
        if (ok) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name + "  (expected " + expected + ", got " + actual + ")");
        }
    }
}
