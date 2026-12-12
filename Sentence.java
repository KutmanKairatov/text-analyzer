package textanalyzer.model;

import java.util.List;

/** One sentence: its original text and the alphabetic words inside it (lower-case). */
public record Sentence(String text, List<String> words) {
    public int wordCount() {
        return words.size();
    }
}
