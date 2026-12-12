package textanalyzer.nlp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Splits a piece of text into alphabetic words and numeric tokens. */
public final class Tokenizer {

    // 1st alternative: numbers such as 2.5, 1,000 or 1.2.3; 2nd alternative: words with apostrophes (don't)
    private static final Pattern TOKEN =
            Pattern.compile("(\\d+(?:[.,]\\d+)*)|([\\p{L}]+(?:['’][\\p{L}]+)*)");

    private Tokenizer() {
    }

    /** Result of one tokenisation: the words and the numbers are kept apart. */
    public record Tokens(List<String> words, List<String> numbers) {
    }

    public static Tokens tokenize(String text) {
        List<String> words = new ArrayList<>();
        List<String> numbers = new ArrayList<>();
        Matcher m = TOKEN.matcher(text);
        while (m.find()) {
            if (m.group(1) != null) {
                numbers.add(m.group(1));
            } else {
                words.add(m.group(2).toLowerCase(Locale.ROOT).replace('’', '\''));
            }
        }
        return new Tokens(words, numbers);
    }
}
