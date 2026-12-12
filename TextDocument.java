package textanalyzer.model;

import java.util.List;

/**
 * The parsed text. It is built once by {@code DocumentParser} and then shared (read-only)
 * by every analysis, so nothing is tokenised twice.
 */
public record TextDocument(String source, String raw, List<Sentence> sentences,
                           List<String> words, List<String> numbers) {

    public int sentenceCount() {
        return sentences.size();
    }

    public int wordCount() {
        return words.size();
    }

    public int charsWithSpaces() {
        return raw.length();
    }

    public int charsWithoutSpaces() {
        int n = 0;
        for (int i = 0; i < raw.length(); i++) {
            if (!Character.isWhitespace(raw.charAt(i))) {
                n++;
            }
        }
        return n;
    }
}
