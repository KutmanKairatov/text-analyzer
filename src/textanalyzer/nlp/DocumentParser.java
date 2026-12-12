package textanalyzer.nlp;

import java.util.ArrayList;
import java.util.List;
import textanalyzer.model.Sentence;
import textanalyzer.model.TextDocument;
import textanalyzer.model.WordLists;

/** Turns raw text into a {@link TextDocument}. The only place where text is parsed. */
public final class DocumentParser {

    private final SentenceSegmenter segmenter;

    public DocumentParser(WordLists lists) {
        this.segmenter = new SentenceSegmenter(lists);
    }

    public TextDocument parse(String source, String rawText) {
        String raw = rawText.strip();
        List<Sentence> sentences = new ArrayList<>();
        List<String> allWords = new ArrayList<>();
        List<String> allNumbers = new ArrayList<>();
        for (String s : segmenter.split(raw)) {
            Tokenizer.Tokens t = Tokenizer.tokenize(s);
            if (t.words().isEmpty() && t.numbers().isEmpty()) {
                continue; // a stray "..." or "?!" is not a sentence
            }
            sentences.add(new Sentence(s, t.words()));
            allWords.addAll(t.words());
            allNumbers.addAll(t.numbers());
        }
        return new TextDocument(source, raw, List.copyOf(sentences), List.copyOf(allWords), List.copyOf(allNumbers));
    }
}
