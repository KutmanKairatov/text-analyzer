package textanalyzer.nlp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import textanalyzer.model.WordLists;

/**
 * Smart sentence segmentation.
 *
 * <p>The text is cut into whitespace-separated chunks. A chunk that ends with . ! or ?
 * is a <i>candidate</i> boundary, and {@link #isBoundary} decides whether it really ends a sentence:
 * <ul>
 *   <li>! and ? always end a sentence;</li>
 *   <li>an ellipsis (... or the single character …) does not, unless it is the end of the text;</li>
 *   <li>a title abbreviation (Dr., Mr., Ms., Prof.) never does;</li>
 *   <li>other abbreviations (e.g., i.e., U.S., etc.) do only when the next word starts with a capital letter;</li>
 *   <li>a single capital letter with a period (an initial, like in J. K. Rowling) does not;</li>
 *   <li>decimals like 2.5 never produce a candidate because the period is inside the chunk.</li>
 * </ul>
 * An empty line always ends a sentence, and so does the end of the text.
 */
public final class SentenceSegmenter {

    private static final String CLOSERS = "\"')]}”’»";

    private final WordLists lists;

    public SentenceSegmenter(WordLists lists) {
        this.lists = lists;
    }

    public List<String> split(String text) {
        List<String> sentences = new ArrayList<>();
        String unix = text.replace("\r\n", "\n").replace('\r', '\n');
        for (String paragraph : unix.split("\n[ \t]*\n\\s*")) {
            splitParagraph(paragraph, sentences);
        }
        return sentences;
    }

    private void splitParagraph(String paragraph, List<String> out) {
        String[] chunks = paragraph.trim().split("\\s+");
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < chunks.length; i++) {
            if (chunks[i].isEmpty()) {
                continue;
            }
            if (current.length() > 0) {
                current.append(' ');
            }
            current.append(chunks[i]);
            String next = i + 1 < chunks.length ? chunks[i + 1] : null;
            if (isBoundary(chunks[i], next)) {
                out.add(current.toString());
                current.setLength(0);
            }
        }
        if (current.length() > 0) {
            out.add(current.toString());
        }
    }

    boolean isBoundary(String chunk, String next) {
        String core = stripClosers(chunk);
        int end = core.length();
        int start = end;
        while (start > 0 && isTerminal(core.charAt(start - 1))) {
            start--;
        }
        if (start == end) {
            return false; // no . ! ? at the end
        }
        String run = core.substring(start);
        if (run.indexOf('!') >= 0 || run.indexOf('?') >= 0) {
            return true;
        }
        if (run.length() > 1 || run.equals("…")) {
            return next == null; // ellipsis: only the end of the text ends the sentence
        }
        // a single period
        String word = stripOpeners(core.substring(0, start));
        if (word.isEmpty()) {
            return true;
        }
        String lower = word.toLowerCase(Locale.ROOT);
        if (lists.titleAbbreviations().contains(lower)) {
            return false;
        }
        if (word.length() == 1 && Character.isUpperCase(word.charAt(0))) {
            return next == null; // an initial: J. K. Rowling
        }
        if (lists.commonAbbreviations().contains(lower + ".")) {
            return next == null || startsWithCapital(next);
        }
        return true;
    }

    private static boolean isTerminal(char c) {
        return c == '.' || c == '!' || c == '?' || c == '…';
    }

    private static String stripClosers(String s) {
        int end = s.length();
        while (end > 0 && CLOSERS.indexOf(s.charAt(end - 1)) >= 0) {
            end--;
        }
        return s.substring(0, end);
    }

    private static String stripOpeners(String s) {
        int i = 0;
        while (i < s.length() && !Character.isLetterOrDigit(s.charAt(i))) {
            i++;
        }
        return s.substring(i);
    }

    private static boolean startsWithCapital(String chunk) {
        String t = stripOpeners(chunk);
        return !t.isEmpty() && Character.isUpperCase(t.charAt(0));
    }
}
