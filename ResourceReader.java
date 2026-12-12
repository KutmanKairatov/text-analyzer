package textanalyzer.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import textanalyzer.model.WordLists;

/** Reads the input text and the dictionary files. */
public final class ResourceReader {

    private ResourceReader() {
    }

    public static String readText(String path) throws IOException {
        return Files.readString(Path.of(path), StandardCharsets.UTF_8);
    }

    /** One word per token, any whitespace, lines starting with # are comments. */
    public static Set<String> readWordSet(Path file) throws IOException {
        Set<String> result = new HashSet<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            for (String token : line.trim().split("\\s+")) {
                result.add(token.toLowerCase());
            }
        }
        return result;
    }

    /** Loads all dictionaries from a folder such as "data". */
    public static WordLists loadWordLists(String folder) throws IOException {
        Path dir = Path.of(folder);
        Set<String> titles = new LinkedHashSet<>();
        Set<String> common = new LinkedHashSet<>();
        for (String line : Files.readAllLines(dir.resolve("abbreviations.txt"), StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("title:")) {
                for (String w : trimmed.substring(6).trim().split("\\s+")) {
                    titles.add(w.toLowerCase());
                }
            } else if (trimmed.startsWith("common:")) {
                for (String w : trimmed.substring(7).trim().split("\\s+")) {
                    common.add(w.toLowerCase());
                }
            }
        }
        return new WordLists(readWordSet(dir.resolve("stopwords.txt")),
                readWordSet(dir.resolve("positive.txt")),
                readWordSet(dir.resolve("negative.txt")),
                titles, common);
    }

    public static void writeText(String path, String content) throws IOException {
        Files.writeString(Path.of(path), content, StandardCharsets.UTF_8);
    }
}
