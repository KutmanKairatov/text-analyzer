package textanalyzer.stats;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import textanalyzer.model.TextDocument;

/** Keyword-in-context concordance: every occurrence with 4 words on each side. */
public final class Kwic {

    public static final int CONTEXT = 4;

    private Kwic() {
    }

    public static List<String> search(TextDocument doc, String target) {
        String t = target.trim().toLowerCase(Locale.ROOT);
        List<String> words = doc.words();
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).equals(t)) {
                String left = String.join(" ", words.subList(Math.max(0, i - CONTEXT), i));
                String right = String.join(" ", words.subList(i + 1, Math.min(words.size(), i + 1 + CONTEXT)));
                lines.add(String.format("%32s  [%s]  %s", left, words.get(i), right));
            }
        }
        return lines;
    }
}
