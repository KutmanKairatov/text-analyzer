# Text Analyzer

A console application in Java that analyses an article, an essay or a customer review: sentence segmentation, syllables, readability scores, vocabulary richness, repeated phrases and negation-aware sentiment.

**Author:** Kairatov Kutman, group SCA-25A, Ala-Too International University
**Project:** Text Analyzer (string processing in Java)

- Website: https://kutmankairatov.github.io/text-analyzer/
- Presentation: https://kutmankairatov.github.io/text-analyzer/presentation.pdf
- Source code: https://github.com/KutmanKairatov/text-analyzer

## Features

| Task | Where |
|------|-------|
| Smart sentence segmentation (abbreviations, decimals, ellipses, initials, `etc.`) | `nlp/SentenceSegmenter.java` |
| Heuristic syllable counter | `nlp/SyllableCounter.java` |
| Flesch Reading Ease and Flesch-Kincaid Grade Level | `stats/Readability.java` |
| Type-Token Ratio and keywords without stop-words | `stats/Vocabulary.java` |
| Repeated 2-grams and 3-grams | `stats/NGrams.java` |
| Negation-aware sentiment scoring | `stats/Sentiment.java` |
| KWIC concordance (bonus) | `stats/Kwic.java` |
| **Custom feature: rhythm profile** | `stats/RhythmProfile.java` |
| Full text report | `report/ReportBuilder.java` |

## Project structure

```
text-analyzer/
├── src/textanalyzer/
│   ├── Main.java                 entry point
│   ├── model/                    TextDocument, Sentence, WordLists (immutable records)
│   ├── io/ResourceReader.java    reads the text and the dictionaries
│   ├── nlp/                      Tokenizer, SentenceSegmenter, SyllableCounter, DocumentParser
│   ├── stats/                    BasicStats, Readability, Vocabulary, NGrams, Sentiment, Kwic, RhythmProfile
│   ├── report/ReportBuilder.java full report
│   └── ui/Menu.java              console menu
├── test/textanalyzer/Tests.java  89 checks, own mini test runner (works offline)
├── data/                         stopwords.txt, positive.txt, negative.txt, abbreviations.txt
├── samples/                      two more example texts
├── docs/                         project website (GitHub Pages) and screenshots
├── article_input.txt             sample from the task
└── analysis_report.txt           report for the sample
```

The text is parsed **once**: `DocumentParser` builds an immutable `TextDocument` (sentences, words, numbers), and every analysis only reads it.

## How it works

**Sentence segmentation.** The text is cut into whitespace chunks. A chunk that ends with `.`, `!` or `?` is a candidate boundary and is checked:

- `!` and `?` always end a sentence;
- an ellipsis (`...` or `…`) does not, unless it is the end of the text;
- title abbreviations (`Dr.`, `Mr.`, `Mrs.`, `Ms.`, `Prof.` ...) never end a sentence;
- other abbreviations (`e.g.`, `i.e.`, `U.S.`, `etc.`, months like `Jan.`) end it only if the next word starts with a capital letter;
- initials (`J. K. Rowling`) do not end it;
- decimals (`2.5`, `1.2.3`) are never candidates, because the period is inside the chunk;
- an empty line always ends a sentence.

The abbreviation lists are read from `data/abbreviations.txt`, so they can be extended without changing the code.

**Tokenizer.** One regular expression finds numbers (`2.5`, `1,000`) and words with apostrophes (`don't`). Alphabetic words and numeric tokens are counted separately.

**Syllables.** Groups of consecutive vowels `a e i o u y` are counted, then:

1. minus 1 for a silent final `-e`, except `-le` after a consonant (`table`, `apple`);
2. minus 1 for a silent `-ed` after a consonant other than `t` or `d` (`reviewed`, but not `wanted`);
3. at least 1 syllable per word.

**Readability.**

- Flesch Reading Ease = 206.835 − 1.015 × (words / sentences) − 84.6 × (syllables / words)
- Flesch-Kincaid Grade = 0.39 × (words / sentences) + 11.8 × (syllables / words) − 15.59

**TTR** = unique words / total words × 100% (case-insensitive).

**Keywords.** Words are counted in a `LinkedHashMap`, stop-words from `stopwords.txt` are removed, and the list is sorted by count; equal counts keep the order of first appearance.

**N-grams.** A sliding window runs inside each sentence, so a phrase never crosses a sentence boundary. Phrases that repeat at least twice are reported. A phrase made only of stop-words (`of the`) is skipped.

**Sentiment.** Each word is looked up in `positive.txt` and `negative.txt`. If `not`, `never`, `no`, `hardly` (or any word ending in `n't`) stands within 2 words before a sentiment word, its polarity is flipped. The window stays inside the sentence. The net score is positive signals minus negative signals.

**KWIC.** Shows every occurrence of a word with 4 words on the left and 4 on the right.

**Custom feature, menu option 8: rhythm profile.** Shows how a text feels to read: reading time (200 words per minute), speaking time (130 words per minute), lexical density (share of content words), the number of words used only once, the longest and shortest sentence, and a histogram of sentence lengths.

## How to run

You need JDK 17 or newer. Run everything from the project root, so that the `data/` folder is found.

```
./run.sh                       # Linux / macOS, asks for the file path
./run.sh article_input.txt     # opens this file directly
run.bat                        # Windows
```

Without the scripts:

```
javac -d out $(find src -name "*.java")
java -cp out textanalyzer.Main
```

Write the full report without the menu:

```
java -cp out textanalyzer.Main --report article_input.txt analysis_report.txt
```

In IntelliJ IDEA: open the folder, mark `src` as Sources Root, run `textanalyzer.Main` with the project root as working directory.

## Menu

| Option | Action |
|--------|--------|
| 1 | Total word count |
| 2 | Unique word count |
| 3 | Average word length |
| 4 | Sentence count |
| 5 | Most frequent words |
| 6 | Longest word |
| 7 | Shortest word |
| **8** | **Rhythm profile (custom feature)** |
| 9 | Readability (Flesch, Flesch-Kincaid) |
| 10 | Vocabulary richness (TTR) and keywords |
| 11 | Repeated phrases (2-grams, 3-grams) |
| 12 | Sentiment with negation |
| 13 | KWIC concordance (bonus) |
| 14 | Save the full report to `analysis_report.txt` |
| 15 | Load another file |
| 0 | Exit |

## Sample report

Input (`article_input.txt`):

```
Dr. Smith reviewed the 2.5 million budget report! Was the final plan clear? Yes, the plan was clear, and the team was not worried.
```

The program prints (`analysis_report.txt`, sections 1 to 4):

```
--- 1. STRUCTURAL METRICS ---
Characters (with spaces):    130
Characters (no spaces):      107
Alphabetic Words:             23
Numeric Tokens:                1 (2.5)
Sentences:                     3
Avg. Sentence Length:       7.67 words

--- 2. READABILITY & VOCABULARY ---
Estimated Syllables:          29
Flesch Reading Ease:       92.38 / 100 (Very Easy)
Flesch-Kincaid Grade:       2.28
Unique Words:                 16
Vocabulary Richness (TTR): 69.57%

--- 4. SENTIMENT & TONE ANALYSIS ---
Positive Signals: "clear" (+1), "clear" (+1), "not worried" (+1, negated)
Negative Signals: None
Net Sentiment Score: +3 (POSITIVE)
```

**Differences from the example in the task.** The numbers above match the example except three lines:

- *Unique words* are 16, not 17. The sentence "Was the final plan clear?" starts with a capital letter. The example counts `Was` and `was` as two words, but they are the same word, so the analyzer compares words case-insensitively. TTR is therefore 69.57%, not 73.91%.
- *Top keywords.* `plan (2)` and `clear (2)` are first. For words with one occurrence the order depends on the tie-break rule (here: first appearance), so the rest of the list can differ from the example.
- *2-grams.* The example shows `"the plan" (2)`, but in this text `the plan` occurs only once (the first sentence has `the final plan`), so no 2-gram repeats.

## Tests

```
./test.sh        # Linux / macOS
test.bat         # Windows
```

89 checks, all passing. The runner is written by hand (no JUnit, so it works offline). It covers:

- sentence segmentation: titles, `e.g.`/`i.e.`, `U.S.`, decimals, versions, ellipsis, `?!`, initials, `etc.`, months, blank lines, quotes, a missing final period;
- tokens: numbers and words with apostrophes;
- syllables: `table`, `apple`, `make`, `queue`, `the`, `Dr`, `reviewed`, `wanted`, `worried`;
- readability numbers of the sample text;
- TTR, keywords, ties, n-grams across sentence boundaries, stop-word-only phrases;
- sentiment: `not good`, a negation 2 and 3 words away, `never`, `hardly`, `no`, `n't`, a negation before a sentence boundary, neutral and mixed texts;
- KWIC with different letter case and a missing word;
- edge cases: empty text, one word, only punctuation, only numbers, Windows line endings;
- the sample report line by line.

## Screenshots

The images are rendered from the real output of the program.

| | |
|---|---|
| ![Menu](docs/img/01_menu.png) | ![Basic statistics](docs/img/02_basic_stats.png) |
| ![Readability and rhythm profile](docs/img/03_readability_rhythm.png) | ![Keywords and n-grams](docs/img/04_keywords_ngrams.png) |
| ![Sentiment](docs/img/05_sentiment.png) | ![KWIC](docs/img/06_kwic.png) |

![Tests](docs/img/07_tests.png)

## Limitations and ideas

- `U.S. Army`: an abbreviation followed by a capital letter is treated as the end of a sentence.
- The syllable counter is a heuristic and can miscount rare words.
- The negation window is 2 words, as the task says, so `I would not call it perfect` is counted as positive.
- Only English is supported; the word lists are small and can be extended in `data/`.
- Ideas: export to JSON, a bigger sentiment dictionary, other languages.
