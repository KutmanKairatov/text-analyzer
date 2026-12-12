package textanalyzer.model;

import java.util.Set;

/** Dictionaries loaded from the data/ folder. */
public record WordLists(Set<String> stopWords, Set<String> positive, Set<String> negative,
                        Set<String> titleAbbreviations, Set<String> commonAbbreviations) {
}
